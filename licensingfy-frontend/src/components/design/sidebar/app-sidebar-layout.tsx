import {SidebarInset, SidebarProvider} from "@/components/ui/sidebar";
import {AppSidebar, AppSidebarProps} from "@/components/design/sidebar/app-sidebar";

export type AppSidebarLayoutProps = AppSidebarProps

export function AppSidebarLayout({children, ...props}: Readonly<AppSidebarLayoutProps>) {
  return <SidebarProvider>
    <AppSidebar
      {...props}
    />
    <SidebarInset
      className="overflow-hidden"
    >
      {children}
    </SidebarInset>
  </SidebarProvider>
}
