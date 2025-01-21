package app_droidtvextras

import (
    "fmt"
    "android/soong/android"
    "android/soong/java"
    "strconv"
)

func init() {
    android.RegisterModuleType("app_droidtvextras_compatible_defaults", app_droidtvextras_DefaultsFactory)
}

func app_droidtvextras_DefaultsFactory() (android.Module) {
    module := java.DefaultsFactory()
    android.AddLoadHook(module, func(ctx android.LoadHookContext) {
        type props struct {
            Static_libs []string
        }
        p := &props{}

        PlatformSdkVersion := ctx.Config().PlatformSdkVersion().String()
        IntPlatformSdkVersion,err := strconv.Atoi(PlatformSdkVersion)
        if err != nil {
            fmt.Printf("%v fail to convert\n", err)
        }
        if IntPlatformSdkVersion < 36 {
            fmt.Println("app_droidtvextras_DefaultsFactory")
            p.Static_libs = append(p.Static_libs, "tvextras-sliceshard-jar")
        }
        ctx.AppendProperties(p)
    })

    return module
}