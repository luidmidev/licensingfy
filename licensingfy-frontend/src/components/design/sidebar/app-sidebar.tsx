import {Sidebar, SidebarFooter, SidebarRail,} from "@/components/ui/sidebar"
import {Separator} from "@/components/ui/separator";
import type {ComponentProps, ReactNode} from "react";
import {AppSidebarUserMenu, type AppSidebarUserMenuProps} from "@/components/design/sidebar/app-sidebar-user-menu";
import {AppSidebarMainMenu, type  MenuGroup} from "@/components/design/sidebar/app-sidebar-main-menu";
import {AppSideBarHeader} from "@/components/design/sidebar/app-sidebar-header";
import type {SrcImage} from "@/components/design/types";

export interface AppSidebarProps extends AppSidebarUserMenuProps, ComponentProps<typeof Sidebar> {
  menuGroups: MenuGroup[],
  grettings: ReactNode,
  appName?: string
  srcIconLight: SrcImage,
  srcIconDark: SrcImage,
}

export function AppSidebar({menuGroups, grettings, appName, srcIconLight, srcIconDark, user, sideBarUserActions, ...props}: Readonly<AppSidebarProps>) {
  return (
    <Sidebar
      collapsible="icon"
      {...props}
    >
      <AppSideBarHeader
        grettings={grettings}
        appName={appName}
        srcIconLight={srcIconLight}
        srcIconDark={srcIconDark}
      />
      <AppSidebarMainMenu
        groups={menuGroups}
      />
      <Separator/>
      <SidebarFooter>
        <AppSidebarUserMenu
          user={user}
          sideBarUserActions={sideBarUserActions}
        />
      </SidebarFooter>
      <SidebarRail/>
    </Sidebar>
  )
}

