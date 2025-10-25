import {Session} from "next-auth";
import {NextRequest, NextResponse} from "next/server";

interface GuardPath {
  paths: string[] | string;
  redirect: string;
}

interface AuthenticatedGuardPath extends GuardPath {
  authorized?: (session: Session) => boolean;
}

interface Guards {
  // Rutas accesibles solo para usuarios no autenticados
  guestOnly: GuardPath[];
  // Rutas accesibles solo para usuarios autenticados (Opcionalmente se puede validar autoridades/roles)
  authenticated: AuthenticatedGuardPath[];
}

const guards: Guards = {
  guestOnly: [
    {
      paths: [
        "/",
        "/sign-in",
        "/sign-up",
        "/forgot-password",
      ],
      redirect: "/dashboard",
    }
  ],
  authenticated: [
    {
      paths: [
        "/dashboard",
        "/profile",
        "/settings",
      ],
      redirect: "/sign-in",
    }
  ],
};


export async function authorized({request, auth}: { request: NextRequest, auth: Session | null }) {
  const {guestOnly, authenticated} = guards;
  const path = request.nextUrl.pathname;
  
  // Verificar rutas de solo invitados (usuarios no autenticados)
  for (const guard of guestOnly) {
    
    // Verificar si la ruta actual coincide con alguna ruta protegida
    if (!matchesAnyPath(path, guard.paths)) {
      // No coincide, continuar con el siguiente guard
      continue;
    }
    
    // Verificar si el usuario está autenticado
    if (auth) {
      // Usuario autenticado, redirigir
      return NextResponse.redirect(toUrl(guard.redirect, request));
    }
    
    // Usuario no autenticado, permitir acceso
    return true;
  }
  
  // Verificar rutas en las que se requiere autenticación
  for (const guard of authenticated) {
    
    // Verificar si la ruta actual coincide con alguna de las rutas protegidas
    if (!matchesAnyPath(path, guard.paths)) {
      // No coincide, continuar con el siguiente guard
      continue;
    }
    
    // Verificar si el usuario está autenticado
    if (!auth) {
      // Usuario no autenticado, redirigir
      return NextResponse.redirect(toUrl(guard.redirect, request));
    }
    
    // Usuario autenticado, pero no se requiere verificar si está autorizado
    if (!guard.authorized) {
      return NextResponse.next();
    }
    
    // Usuario autenticado, verificar autorización adicional
    if (!guard.authorized(auth)) {
      // Usuario no autorizado, redirigir
      return NextResponse.redirect(toUrl(guard.redirect, request));
    }
    
    // Usuario autorizado, permitir acceso
    return true;
    
  }
  
  // Para rutas no configuradas, permitir acceso por defecto
  return true;
}

function matchesAnyPath(currentPath: string, patternsPaths: string[] | string): boolean {
  if (typeof patternsPaths === 'string') {
    patternsPaths = [patternsPaths];
  }
  return patternsPaths.some(pattern => {
    if (pattern.endsWith('*')) {
      const basePath = pattern.slice(0, -1);
      return currentPath === basePath || currentPath.startsWith(basePath);
    }
    return currentPath === pattern;
  });
}

function toUrl(redirect: string, req: NextRequest): URL {
  return new URL(redirect, req.url);
}