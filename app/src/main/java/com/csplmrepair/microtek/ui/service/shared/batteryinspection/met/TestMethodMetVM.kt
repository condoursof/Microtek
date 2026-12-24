package com.csplmrepair.microtek.ui.service.shared.batteryinspection.met

import android.content.Context
import androidx.lifecycle.ViewModel
import com.csplmrepair.microtek.data.model.MetDataModels
import com.csplmrepair.microtek.R
import com.csplmrepair.microtek.data.retrofit.client.ApiClient
import com.csplmrepair.microtek.data.model.MetDataTitle
import com.csplmrepair.microtek.ui.utils.Constant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class TestMethodMetVM: ViewModel() {

   private val executor: ExecutorService = Executors.newSingleThreadExecutor()

   private val _metDataUpdates = MutableStateFlow(TestMethodMetState())
   val metDataUpdates: StateFlow<TestMethodMetState> = _metDataUpdates

   fun getMetDataDetails(jobNo: String){
     _metDataUpdates.value = TestMethodMetState(isLoading = true)
      metDataDetails(jobNo)
   }

   fun getMetDataTitles(context: Context): MetDataTitle {
     return  MetDataTitle(
        context.resources.getString(R.string.cycle),
        context.resources.getString(R.string.start_date_time),
        context.resources.getString(R.string.end_date_time),
        context.resources.getString(R.string.total_time_hr_min),
        context.resources.getString(R.string.charger_voltage),
        context.resources.getString(R.string.start_date_time),
        context.resources.getString(R.string.update_date_time))
   }


   fun getMetDataAdaptor(list:List<MetDataModels>):TestMethodMetAdaptor{
      return TestMethodMetAdaptor(list)
   }


   fun metDataDetails(jobNo: String?) {

      executor.execute(Runnable {
         ApiClient.getApiCall().getMetDataDetail(jobNo)
            .enqueue(object : Callback<MutableList<MetDataModels>> {
               override fun onResponse(call: Call<MutableList<MetDataModels>>,
                                       response: Response<MutableList<MetDataModels>>) {

                  val body = response.body()

                  if (response.isSuccessful && !body.isNullOrEmpty()) {

                     _metDataUpdates.value = TestMethodMetState(
                        isLoading = false,
                        error = null,
                        data = body
                     )

                  } else {

                     _metDataUpdates.value = TestMethodMetState(
                        isLoading = false,
                        error = Constant.DetailNotFound
                     )
                  }
               }

               override fun onFailure(call: Call<MutableList<MetDataModels>>, t: Throwable?) {
                  _metDataUpdates.value = TestMethodMetState(isLoading = false,error = Constant.TrySomeTimeLater)

               }
            })
      })
   }


}