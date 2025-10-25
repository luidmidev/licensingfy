import NextAuth from "next-auth";
import {JWT} from "next-auth/jwt";
import {parseError} from "@/lib/errors";
import {decodeJwt, JWTPayload} from "jose";
import logger from "@/lib/logger";
import Keycloak from "@auth/core/providers/keycloak";
import Credentials from "@auth/core/providers/credentials";
import {TokenSet} from "@auth/core/types";
import axios from "axios";
import {authorized} from "@/lib/guards";

const CLIENT_ID = process.env.KEYCLOAK_ID as string;
const CLIENT_SECRET = process.env.KEYCLOAK_SECRET as string;
const KEYCLOAK_ISSUER = process.env.KEYCLOAK_ISSUER as string;
const KEYCLOAK_TOKEN_ENDPOINT = `${KEYCLOAK_ISSUER}/protocol/openid-connect/token`;
const KEYCLOAK_USERINFO_ENDPOINT = `${KEYCLOAK_ISSUER}/protocol/openid-connect/userinfo`;

interface UserInfoResponse {
  sub: string;
  name?: string;
  preferred_username?: string;
  email?: string;
  picture?: string;
}

function mapRoles(token: JWTPayload): string[] {
  if (token.resource_access) {
    const resourceAccess = token.resource_access as Record<string, { roles: string[] }>;
    return resourceAccess[CLIENT_ID]?.roles || [];
  }
  return []
}

function updateToken(token: JWT, tokenSet: TokenSet): JWT {
  if (!tokenSet.access_token) {
    throw new Error("No access token in token set");
  }
  if (!tokenSet.refresh_token) {
    throw new Error("No refresh token in token set");
  }
  
  return {
    ...token,
    accessToken: tokenSet.access_token,
    accessTokenExpires: Date.now() + (tokenSet.expires_in as number) * 1000,
    refreshToken: tokenSet.refresh_token,
    refreshTokenExpires: Date.now() + (tokenSet.refresh_expires_in as number) * 1000,
    roles: mapRoles(decodeJwt(tokenSet.access_token)),
  }
}

async function refreshAccessToken(token: JWT): Promise<JWT> {
  try {
    const params = new URLSearchParams({
      grant_type: 'refresh_token',
      client_id: CLIENT_ID,
      client_secret: CLIENT_SECRET,
      refresh_token: token.refreshToken,
    });
    
    const response = await axios.post<TokenSet>(
      KEYCLOAK_TOKEN_ENDPOINT,
      params.toString(),
      {
        headers: {
          'Content-Type': 'application/x-www-form-urlencoded',
        },
      }
    );
    
    return updateToken(token, response.data);
  } catch (error) {
    logger.error("Error refreshing token", error);
    return {
      ...token,
      error: "RefreshAccessTokenError",
    }
  }
}


export const {handlers, signIn, signOut, auth} = NextAuth({
  providers: [
    Keycloak(
      {
        checks: ["pkce", "state"],
        idToken: true,
        clientId: CLIENT_ID,
        clientSecret: CLIENT_SECRET,
        issuer: KEYCLOAK_ISSUER,
        authorization: {
          url: `${KEYCLOAK_ISSUER}/protocol/openid-connect/auth`,
          params: {
            response_type: "code",
            scope: "openid profile email",
          },
        },
        token: KEYCLOAK_TOKEN_ENDPOINT,
        userinfo: KEYCLOAK_USERINFO_ENDPOINT,
        profile(profile) {
          return {
            id: profile.sub,
            name: profile.name ?? profile.preferred_username,
            email: profile.email,
            image: profile.picture,
          }
        },
      }
    ),
    Credentials({
      credentials: {
        username: {label: "Username", type: "text"},
        password: {label: "Password", type: "password"},
      },
      async authorize(credentials) {
        const {username, password} = credentials || {};
        if (!username) throw new Error("Email is required");
        if (!password) throw new Error("Password is required");
        try {
          
          const params = new URLSearchParams({
            grant_type: 'password',
            client_id: CLIENT_ID,
            client_secret: CLIENT_SECRET,
            username: username as string,
            password: password as string,
            scope: 'openid email profile',
          });
          
          const tokenResponse = await axios.post<TokenSet>(
            KEYCLOAK_TOKEN_ENDPOINT,
            params.toString(),
            {
              headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
              },
            }
          );
          
          const tokenSet = tokenResponse.data;
          
          const userInfoResponse = await axios.get<UserInfoResponse>(KEYCLOAK_USERINFO_ENDPOINT, {
            headers: {
              Authorization: `Bearer ${tokenSet.access_token}`,
            },
          });
          
          const user = userInfoResponse.data;
          
          return {
            id: user.sub,
            name: user.name || user.preferred_username,
            email: user.email,
            image: user.picture,
            token: tokenSet,
          }
          
        } catch (error) {
          throw new Error(parseError(error).description);
        }
      },
    }),
  
  ],
  session: {
    strategy: "jwt",
    maxAge: 2592000
  },
  callbacks: {
    authorized: authorized,
    async signIn({user, account}) {
      if (account && user) {
        // Dado que se puede iniciar sesion tanto desde el proveedor de keycloak como desde el de credenciales
        // Si es desde credenciales, se copian los tokens al account tal como lo haría next-auth de forma nativa
        // con oauth, para que luego estén disponibles en el callback jwt
        // (Esto puede considerar como un "truco", ya que si bien es un credentials provider, en realidad se lo
        // quiere tratar como un oauth provider)
        logger.debug("account:", account);
        if (account.provider == "credentials" && "token" in user && user.token) {
          Object.assign(account, user.token)
          delete user.token;
        }
        return true;
      }
      return '/unauthorized';
    },
    
    async jwt({token, user, account}) {
      if (user && account) {
        logger.debug("Inicialización de la sesión, account: ", account);
        return updateToken(token, account);
      }
      
      if (Date.now() < token.accessTokenExpires) {
        if (logger.isLevelEnabled("debug")) {
          logger.debug("Access token is valid", {
            accessTokenExpiresIn: (token.accessTokenExpires - Date.now()) / 1000,
            refreshTokenExpiresIn: (token.refreshTokenExpires - Date.now()) / 1000
          });
        }
        return token;
      }
      
      if (Date.now() < token.refreshTokenExpires) {
        logger.debug("Access token has expired, refreshing...");
        return await refreshAccessToken(token);
      }
      
      logger.debug("Refresh token has expired, user must sign in again");
      return {
        ...token,
        error: "RefreshTokenExpired"
      };
    },
    async session({session, token}) {
      session.accessToken = token.accessToken
      session.accessTokenExpires = token.accessTokenExpires;
      session.error = token.error;
      session.roles = token.roles;
      return session;
    },
  },
});


declare module "next-auth" {
  interface Session {
    accessToken: string;
    accessTokenExpires: number,
    error?: string;
    roles: string[];
  }
}

declare module "next-auth/jwt" {
  export interface JWT {
    accessToken: string;
    accessTokenExpires: number,
    refreshToken: string
    refreshTokenExpires: number
    roles: string[];
    error?: string;
  }
}