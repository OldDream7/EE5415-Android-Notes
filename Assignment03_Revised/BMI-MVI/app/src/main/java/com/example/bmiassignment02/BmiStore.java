package com.example.bmiassignment02;

import androidx.lifecycle.*;

public class BmiStore extends ViewModel {
    private final MutableLiveData<BmiState> state = new MutableLiveData<>(new BmiState(null));

    public LiveData<BmiState> state() {
        return state;
    }

    public void dispatch(BmiIntent intent) {
        state.setValue(BmiReducer.reduce(state.getValue(), intent));
    }
}
