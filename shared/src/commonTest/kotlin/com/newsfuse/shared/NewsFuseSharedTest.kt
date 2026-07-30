package com.newsfuse.shared

import kotlin.test.Test
import kotlin.test.assertSame

class NewsFuseSharedTest {
    @Test
    fun sharedModuleIsAvailable() {
        assertSame(NewsFuseShared, NewsFuseShared)
    }
}
