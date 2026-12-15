package com.example.logic

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.example.data.model.AppIconAlias

/**
 * Switches between declared launcher activity-aliases (GhostLock, Calculator, Notes, Clock)
 * while guaranteeing that exactly one launcher entry remains enabled.
 */
object AppIconSwitcher {
  fun applyAlias(context: Context, targetAlias: AppIconAlias): Boolean {
    return runCatching {
      val pm = context.packageManager
      val pkg = context.packageName

      // Enable the target alias first so the app is never left without a launcher icon
      val targetComponent = ComponentName(pkg, targetAlias.aliasClassName)
      pm.setComponentEnabledSetting(
        targetComponent,
        PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
        PackageManager.DONT_KILL_APP
      )

      // Disable all other aliases
      AppIconAlias.entries
        .filter { it != targetAlias }
        .forEach { alias ->
          val component = ComponentName(pkg, alias.aliasClassName)
          pm.setComponentEnabledSetting(
            component,
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP
          )
        }
      true
    }.getOrDefault(false)
  }
}
