package com.example.template.core.common

import javax.inject.Qualifier

/** Qualifier for the process-wide [kotlinx.coroutines.CoroutineScope]. */
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class ApplicationScope
