package app.aapam.patches.cheq.home

import app.aapam.patches.cheq.shared.Constants
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

@Suppress("unused")
val cheqDefaultDashboardTabPatch = patch(
    name = "Default to Dashboard Tab",
    description = "Always opens the Home dashboard on launch instead of the CheQ Credit Card (AU) application tab.",
) {
    compatibleWith(Constants.COMPATIBILITY_CHEQ)

    execute {
        // 1. Force HomeHeaderViewModel to pick HomeHeaderType.HOME instead of server-marked CCC active tab.
        val headerNavClass =
            "Lcom/cheq/home/domain/entities/HomeHeaderModel\$HomeHeaderNavigationModel;"
        mutableClassDefByOrNull(headerNavClass)?.let { navClass ->
            val target = navClass.methods.firstOrNull {
                it.name == "isActive" && it.returnType == "Ljava/lang/Boolean;"
            } ?: return@let

            val replacement = ImmutableMethod(
                target.definingClass,
                target.name,
                target.parameters,
                target.returnType,
                target.accessFlags,
                target.annotations,
                target.hiddenApiRestrictions,
                MutableMethodImplementation(3),
            ).toMutable()
            replacement.addInstructions(
                0,
                """
                    invoke-virtual { p0 }, $headerNavClass->getId()Lcom/cheq/home/domain/entities/HomeHeaderType;
                    move-result-object v0
                    sget-object v1, Lcom/cheq/home/domain/entities/HomeHeaderType;->HOME:Lcom/cheq/home/domain/entities/HomeHeaderType;
                    if-ne v0, v1, :not_home
                    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                    return-object v0
                    :not_home
                    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                    return-object v0
                """,
            )
            navClass.methods.remove(target)
            navClass.methods.add(replacement)
        }

        // 2. Prevent BottomBarItem server config from pre-selecting CCC tabs on launch.
        val tabDataClass = "Lcom/cheq/bottom_bar/presentation/models/TabData;"
        mutableClassDefByOrNull(tabDataClass)?.let { tabClass ->
            val target = tabClass.methods.firstOrNull {
                it.name == "getPreSelected" && it.returnType == "Ljava/lang/Boolean;"
            } ?: return@let

            val replacement = ImmutableMethod(
                target.definingClass,
                target.name,
                target.parameters,
                target.returnType,
                target.accessFlags,
                target.annotations,
                target.hiddenApiRestrictions,
                MutableMethodImplementation(3),
            ).toMutable()
            replacement.addInstructions(
                0,
                """
                    invoke-virtual { p0 }, $tabDataClass->getType()Ljava/lang/String;
                    move-result-object v0
                    const-string v1, "CCC"
                    invoke-static { v0, v1 }, Lkotlin/jvm/internal/Intrinsics;->b(Ljava/lang/Object;Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :use_original
                    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                    return-object v0
                    :use_original
                    iget-object v0, p0, $tabDataClass->preSelected:Ljava/lang/Boolean;
                    return-object v0
                """,
            )
            tabClass.methods.remove(target)
            tabClass.methods.add(replacement)
        }
    }
}
