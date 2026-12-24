package com.csplmrepair.microtek.ui.utils.cameragallery.takeimagev2.name

import com.csplmrepair.microtek.ui.utils.cameragallery.takeimagev2.util.DateUtil

sealed class Register {

    class Path: Register(){

        companion object {

            fun filePath(values: ImageFileName): String = path(values, "") + ".jpg"
            fun filePath(values: ImageFileName, prefix: String): String = path(values, prefix) + ".jpg"
            fun path(value: ImageFileName, prefix: String): String =
                "${DateUtil.obj.dateTime()}_${prefix}_${value}"
        }

        fun get(values: ImageFileName): String {
            return path(values,"") +".jpg"
        }

        fun get(values: ImageFileName, prefix:String): String {
            return path(values,prefix) +".jpg"
        }

        fun path(value:ImageFileName, prefix:String): String = "${DateUtil.obj.dateTime()}_${prefix}_${value}"

    }

    class Dir: Register(){

        companion object{

            fun value(value: ImageDirName): String{

                when(value){

                    ImageDirName.DEFAULT_DIR ->{

                        return "/Microtek"
                    }

                    ImageDirName.MICROTEK_IMG_DIR ->{

                        return "MicrotekImages"
                    }

                    ImageDirName.MICROTEK_DATA_DIR ->{

                        return "Microtek Data"
                    }

                }


            }

        }



    }


}