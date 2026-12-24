package com.csplmrepair.microtek.ui.base;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class BaseViewModel extends ViewModel {

    private final MutableLiveData<String> _errorLiveData = new MutableLiveData<>();
    private final LiveData<String> errorLiveData = _errorLiveData;

    private final MutableLiveData<String> _messageLiveData = new MutableLiveData<>();
    private final LiveData<String> messageLiveData = _messageLiveData;

    private final MutableLiveData<Boolean> _loaderLiveData = new MutableLiveData<>();
    private final LiveData<Boolean> loaderLiveData = _loaderLiveData;

    public LiveData<String> getErrorLiveData() {
        return errorLiveData;
    }

    public LiveData<String> getMessageLiveData() {
        return messageLiveData;
    }
    public LiveData<Boolean> getLoaderLiveData() {
        return loaderLiveData;
    }

    public void setError(String  errorMessage) {
        _errorLiveData.postValue(errorMessage);
    }

    public void setMessage(String message) {
        _messageLiveData.postValue(message);
    }

    public void setLoader(boolean showLoader) {
        _loaderLiveData.postValue(showLoader);
    }



}
