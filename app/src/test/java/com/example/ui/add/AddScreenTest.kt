package com.example.ui.add

import android.net.Uri
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import org.junit.Assert.assertNotNull

@RunWith(RobolectricTestRunner::class)
class AddScreenTest {
    @Test
    fun testUri() {
        val file = File("test.jpg")
        val uri = Uri.fromFile(file)
        assertNotNull(uri)
    }
}
