package app.revanced.patches.youtube.misc.missingresources.fingerprints

import app.revanced.patcher.extensions.or
import app.revanced.patcher.fingerprint.method.impl.MethodFingerprint
import com.android.tools.smali.dexlib2.AccessFlags

object PivotBarTabDrawableFingerprint : MethodFingerprint(
    returnType = "Landroid/view/View;",
    accessFlags = AccessFlags.PUBLIC or AccessFlags.FINAL,
    parameters = listOf(
        "Landroid/graphics/drawable/Drawable;",
        "Ljava/lang/CharSequence;",
        "Z",
        "I",
        "Ljava/util/Map;",
        "Lauda;",
        "Lj\$/util/Optional;"
    ),
    customFingerprint = { methodDef, classDef ->
        methodDef.name == "b" && classDef.type == "Lcom/google/android/apps/youtube/app/ui/pivotbar/PivotBar;"
    }
)