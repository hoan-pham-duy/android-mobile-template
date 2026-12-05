package com.example.template.core.monitoring

/**
 * A product analytics event. Keep [type] in snake_case and under 40 characters, and
 * never put personally identifiable information in [params].
 */
data class AnalyticsEvent(
    val type: String,
    val params: Map<String, String> = emptyMap(),
) {
    object Types {
        const val SCREEN_VIEW = "screen_view"
        const val SELECT_CONTENT = "select_content"
        const val REFRESH = "refresh"
        const val SETTING_CHANGED = "setting_changed"
    }

    object Params {
        const val SCREEN_NAME = "screen_name"
        const val CONTENT_TYPE = "content_type"
        const val ITEM_ID = "item_id"
        const val SETTING_NAME = "setting_name"
        const val SETTING_VALUE = "setting_value"
    }
}
