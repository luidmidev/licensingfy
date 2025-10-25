"use client"

import {ChevronsUpDown,} from "lucide-react"
import {Avatar, AvatarFallback, AvatarImage,} from "@/components/ui/avatar"
import {DropdownMenu, DropdownMenuContent, DropdownMenuGroup, DropdownMenuItem, DropdownMenuLabel, DropdownMenuPortal, DropdownMenuSeparator, DropdownMenuTrigger,} from "@/components/ui/dropdown-menu"
import {SidebarMenu, SidebarMenuButton, SidebarMenuItem, useSidebar,} from "@/components/ui/sidebar"
import {Fragment, ReactNode} from "react";

export type AppSidebarUserActions = {
  groupKey: string
  actions: {
    actionKey: string
    label: string
    icon: ReactNode
    onClick: () => void
  }[]
}[];

export interface AppSidebarUserMenuProps {
  user: {
    name?: string | null
    email?: string | null
    image?: string | null
  },
  sideBarUserActions?: AppSidebarUserActions,
}


export function AppSidebarUserMenu({user, sideBarUserActions = []}: Readonly<AppSidebarUserMenuProps>) {
  
  const {isMobile} = useSidebar()
  
  return <SidebarMenu>
    <SidebarMenuItem>
      <DropdownMenu modal={true}>
        <DropdownMenuTrigger asChild>
          <SidebarMenuButton
            size="lg"
            className="data-[state=open]:bg-sidebar-accent data-[state=open]:text-sidebar-accent-foreground"
          >
            <UseraAvatar user={user}/>
            <ChevronsUpDown className="ml-auto size-4"/>
          </SidebarMenuButton>
        </DropdownMenuTrigger>
        <DropdownMenuPortal>
          <DropdownMenuContent
            className="w-[--radix-dropdown-menu-trigger-width] min-w-56 rounded-lg"
            side={isMobile ? "bottom" : "right"}
            align="end"
            sideOffset={4}
          >
            <DropdownMenuLabel className="p-0 font-normal">
              <div className="flex items-center gap-2 px-1 py-1.5 text-left text-sm">
                <UseraAvatar user={user}/>
              </div>
            </DropdownMenuLabel>
            <DropdownMenuSeparator/>
            {sideBarUserActions.map((group, index) => {
              return <Fragment
                key={group.groupKey}
              >
                <DropdownMenuGroup>
                  {group.actions.map(action => (
                    <DropdownMenuItem
                      key={action.actionKey}
                      onClick={action.onClick}
                    >
                      {action.icon}
                      {action.label}
                    </DropdownMenuItem>
                  ))}
                </DropdownMenuGroup>
                {index < sideBarUserActions.length - 1 && <DropdownMenuSeparator/>}
              </Fragment>
            })}
          </DropdownMenuContent>
        </DropdownMenuPortal>
      </DropdownMenu>
    </SidebarMenuItem>
  </SidebarMenu>;
}


function UseraAvatar({user}: Readonly<AppSidebarUserMenuProps>) {
  const name = user.name || 'Usuario sin nombre'
  return <>
    <Avatar className="h-8 w-8 rounded-lg">
      <AvatarImage src={user.image ?? undefined}/>
      <AvatarFallback className="rounded-lg">
        {name[0]}
      </AvatarFallback>
    </Avatar>
    <div className="grid flex-1 text-left text-sm leading-tight">
      <span className="truncate font-semibold">{name}</span>
      <span className="truncate text-xs">{user.email}</span>
    </div>
  </>
}
