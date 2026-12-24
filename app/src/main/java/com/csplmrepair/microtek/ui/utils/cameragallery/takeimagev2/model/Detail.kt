package com.csplmrepair.microtek.ui.utils.cameragallery.takeimagev2.model

import android.net.Uri
import java.io.File

data class Detail(
    val file: File?,
    val encodedString: String?,
    val path: String?,
    val uri: Uri
)