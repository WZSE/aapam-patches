package app.aapam.patches.hotstarmobile.misc

import app.aapam.patches.hotstarmobile.shared.Constants
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

private const val ADAPTIVE_TAB_CONTAINER =
    "Lcom/hotstar/bff/models/widget/BffAdaptiveTabContainerWidget;"
private const val TAB_FILTER_HELPER =
    "Lapp/aapam/extension/hotstarmobile/LiveAdTabFilter;"

@Suppress("unused")
val hideMobileLiveAdTabsPatch = patch(
    name = "Hide live ad tabs",
    description = "Hides sponsored tabs and buttons (like Order Food and Shop) during live matches.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_HOTSTAR_MOBILE)
    category("Mobile")
    extendWith("extensions/extension.mpe")

    execute {
        val container = mutableClassDefBy(ADAPTIVE_TAB_CONTAINER)
        val ctor = container.methods.firstOrNull {
            it.name == "<init>" &&
                it.parameterTypes == listOf(
                    "Lcom/hotstar/bff/models/widget/BffWidgetCommons;",
                    "Ljava/util/List;",
                    "Ljava/util/List;",
                    "Ljava/util/List;",
                    "Ljava/util/ArrayList;",
                )
        } ?: error("Constructor not found in $ADAPTIVE_TAB_CONTAINER")

        ctor.addInstructions(
            0,
            """
                invoke-static { p2 }, $TAB_FILTER_HELPER->filterTabs(Ljava/util/List;)Ljava/util/List;
                move-result-object p2
                invoke-static { p3 }, $TAB_FILTER_HELPER->filterTabs(Ljava/util/List;)Ljava/util/List;
                move-result-object p3
                invoke-static { p4 }, $TAB_FILTER_HELPER->filterTabs(Ljava/util/List;)Ljava/util/List;
                move-result-object p4
                invoke-static { p5 }, $TAB_FILTER_HELPER->filterTabsArrayList(Ljava/util/ArrayList;)Ljava/util/ArrayList;
                move-result-object p5
            """,
        )
    }
}
