package io.github.catalindp.daytine.model

import androidx.annotation.StringRes
import io.github.catalindp.daytine.R

// ids are saved in DataStore, don't change them
enum class Hint(
    val id: String,
    @StringRes val title: Int,
    @StringRes val body: Int,
    @StringRes val action: Int? = null
) {
    TASK_EXACT_ALARMS(
        "task_exact_alarms",
        R.string.hint_task_exact_alarms_title,
        R.string.hint_task_exact_alarms_body,
        R.string.common_allow
    ),
    HOME_STATS("home_stats", R.string.hint_home_stats_title, R.string.hint_home_stats_body),
    HOME_TAP_TASK("home_tap_task", R.string.hint_home_tap_task_title, R.string.hint_home_tap_task_body),
    TASK_ADD("task_add", R.string.hint_task_add_title, R.string.hint_task_add_body),
    TASK_SWIPE_DELETE("task_swipe_delete", R.string.hint_task_swipe_delete_title, R.string.hint_task_swipe_delete_body),
    TASK_DAY_SELECTOR("task_day_selector", R.string.hint_task_day_selector_title, R.string.hint_task_day_selector_body);

    companion object {
        // Only the first pending hint is shown, so order matters
        val home = listOf(HOME_STATS, HOME_TAP_TASK)
        val tasks = listOf(TASK_EXACT_ALARMS, TASK_ADD, TASK_SWIPE_DELETE, TASK_DAY_SELECTOR)
    }
}

fun List<Hint>.firstPending(dismissed: Set<String>?): Hint? =
    if (dismissed == null) null else firstOrNull { it.id !in dismissed }
