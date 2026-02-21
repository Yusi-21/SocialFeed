package com.mirea.socialfeed.data

sealed class LoadingState <out T> {
    object Loading : LoadingState<Nothing>()
    data class Success<T>(val data: T) : LoadingState<T>()
    data class Error(val message: String) : LoadingState<Nothing>()

    fun isSuccess(): Boolean = this is Success
    fun isLoading(): Boolean = this is Loading
    fun isError(): Boolean = this is Error
}