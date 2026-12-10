package app.revanced.patches.youtube.misc.missingresources.bytecode.patch

import app.revanced.patcher.annotation.Name
import app.revanced.patcher.data.BytecodeContext
import app.revanced.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.revanced.patcher.extensions.InstructionExtensions.getInstruction
import app.revanced.patcher.patch.BytecodePatch
import app.revanced.patcher.patch.annotations.DependsOn
import app.revanced.patcher.util.smali.ExternalLabel
import app.revanced.patches.youtube.misc.missingresources.fingerprints.IconTypeForNumberFingerprint
import app.revanced.patches.youtube.misc.missingresources.fingerprints.NavigationBarGetDrawableFingerprint
import app.revanced.patches.youtube.misc.missingresources.fingerprints.PivotBarTabDrawableFingerprint
import app.revanced.shared.annotation.YouTubeCompatibility
import app.revanced.shared.extensions.exception
import app.revanced.shared.patches.mapping.ResourceMappingPatch

@Name("add-missing-resources-bytecode-patch")
@DependsOn([ResourceMappingPatch::class])
@YouTubeCompatibility
class AddMissingResourcesBytecodePatch : BytecodePatch(
    listOf(
        PivotBarTabDrawableFingerprint,
        NavigationBarGetDrawableFingerprint,
        IconTypeForNumberFingerprint
    )
) {
    override fun execute(context: BytecodeContext) {
        // 1. Replace missing 0 drawable IDs with 16.40.36's transparent drawable (0x7f080115)
        NavigationBarGetDrawableFingerprint.result?.mutableMethod?.apply {
            addInstructionsWithLabels(
                0,
                """
                    if-nez p1, :original
                    const p1, 0x7f080115
                """,
                ExternalLabel("original", getInstruction(0))
            )
        } ?: throw NavigationBarGetDrawableFingerprint.exception

        // 2. Remap server-sent Cairo IconType numbers to 16.40.36's native 2021 armu enum IDs
        IconTypeForNumberFingerprint.result?.mutableMethod?.apply {
            addInstructionsWithLabels(
                0,
                """
                    sparse-switch p0, :cairo_switch
                    goto :original

                    :cairo_switch
                    .sparse-switch
                        0x482 -> :tab_home           # 1154 TAB_HOME_CAIRO -> 406 PIVOT_HOME (Vector)
                        0x483 -> :tab_subscriptions  # 1155 TAB_SUBSCRIPTIONS_CAIRO -> 408 PIVOT_SUBSCRIPTIONS (Vector)
                        0x484 -> :tab_activity       # 1156 TAB_ACTIVITY_CAIRO -> 355 TAB_ACTIVITY (Bell)
                        0x485 -> :tab_explore        # 1157 TAB_SHORTS_CAIRO -> 292 TAB_EXPLORE (Compass)
                        0x488 -> :search             # 1160 SEARCH_CAIRO -> 60 SEARCH
                        0x489 -> :creation_tab       # 1161 CREATION_TAB_LARGE_CAIRO -> 734 CREATION_TAB_LARGE
                        0x48a -> :settings           # 1162 SETTINGS_CAIRO -> 44 SETTINGS
                        0x4a1 -> :notifications      # 1185 NOTIFICATIONS_CAIRO -> 264 NOTIFICATIONS
                    .end sparse-switch

                    :tab_home
                    const/16 p0, 0x196
                    goto :original

                    :tab_subscriptions
                    const/16 p0, 0x198
                    goto :original

                    :tab_activity
                    const/16 p0, 0x163
                    goto :original

                    :search
                    const/16 p0, 0x3c
                    goto :original

                    :creation_tab
                    const/16 p0, 0x2de
                    goto :original

                    :settings
                    const/16 p0, 0x2c
                    goto :original

                    :notifications
                    const/16 p0, 0x108
                    goto :original

                    :tab_explore
                    const/16 p0, 0x124
                    goto :original
                """,
                ExternalLabel("original", getInstruction(0))
            )
        } ?: throw IconTypeForNumberFingerprint.exception
        
        val outlineLibraryId = ResourceMappingPatch.resourceMappings.single {
            it.type == "drawable" && it.name == "yt_outline_library_black_24"
        }.id
        val fillLibraryId = ResourceMappingPatch.resourceMappings.single {
            it.type == "drawable" && it.name == "yt_fill_library_black_24"
        }.id

        PivotBarTabDrawableFingerprint.result?.mutableMethod?.apply {
            addInstructionsWithLabels(
                0,
                """
                    if-eqz p1, :set_library_icon
                    invoke-virtual {p1}, Landroid/graphics/drawable/Drawable;->getIntrinsicWidth()I
                    move-result v0
                    const/4 v1, 0x2
                    if-gt v0, v1, :skip_library_icon
                    :set_library_icon
                    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;
                    move-result-object v0
                    new-instance p1, Landroid/graphics/drawable/StateListDrawable;
                    invoke-direct {p1}, Landroid/graphics/drawable/StateListDrawable;-><init>()V
                    const/4 v1, 0x1
                    new-array v1, v1, [I
                    const/4 v2, 0x0
                    const v3, 0x10100a1
                    aput v3, v1, v2
                    const v3, $fillLibraryId
                    invoke-virtual {v0, v3}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;
                    move-result-object v3
                    invoke-virtual {p1, v1, v3}, Landroid/graphics/drawable/StateListDrawable;->addState([ILandroid/graphics/drawable/Drawable;)V
                    new-array v1, v2, [I
                    const v3, $outlineLibraryId
                    invoke-virtual {v0, v3}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;
                    move-result-object v3
                    invoke-virtual {p1, v1, v3}, Landroid/graphics/drawable/StateListDrawable;->addState([ILandroid/graphics/drawable/Drawable;)V
                """,
                ExternalLabel("skip_library_icon", getInstruction(0))
            )
        } ?: throw PivotBarTabDrawableFingerprint.exception
    }
}
