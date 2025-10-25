"use client"

import Image from "next/image";
import {useTheme} from "next-themes";
import {ComponentProps, useMemo} from "react";
import {SrcImage} from "@/components/design/types";


export interface AppIconProps extends Omit<ComponentProps<typeof Image>, "src" | "alt"> {
  srcLight: SrcImage;
  srcDark: SrcImage;
}

export default function AppIcon({srcLight, srcDark, ...props}: Readonly<AppIconProps>) {
  const {resolvedTheme} = useTheme();
  
  const src = useMemo(() => resolvedTheme === "dark" ? srcDark : srcLight, [srcDark, srcLight, resolvedTheme]);
  
  return (
    <Image
      {...props}
      src={src}
      alt="App Icon"
    />
  )
}