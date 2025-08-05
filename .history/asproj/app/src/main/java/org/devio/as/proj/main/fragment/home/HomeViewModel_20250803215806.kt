package org.devio.`as`.proj.main.fragment.home

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.SavedStateHandle
import org.devio.`as`.proj.main.http.ApiFactory
import org.devio.`as`.proj.main.http.api.HomeApi
import org.devio.`as`.proj.main.model.HomeModel
import org.devio.`as`.proj.main.model.TabCategory
import org.devio.hi.library.restful.HiCallback
import org.devio.hi.library.restful.HiResponse
import org.devio.hi.library.restful.annotation.CacheStrategy

/**
 * @description: 继承自viewModel$
 * @author: $
 * @date: $ $
 */
//声明savedStateHandle来存储数据
class HomeViewModel(private val savedState: SavedStateHandle) : ViewModel() {

    companion object {
        private const val TAG = "HomeViewModelxxx"
    }

    fun queryCategoryTabs(): LiveData<List<TabCategory>?> {
        Log.d(TAG, "queryCategoryTabs: 开始查询分类标签")
        val liveData = MutableLiveData<List<TabCategory>?>()
        val memCache = savedState.get<List<TabCategory>?>("categoryTabs")
        Log.d(TAG, "queryCategoryTabs: 从缓存获取数据: $memCache")
        if (memCache != null) {
            Log.d(TAG, "queryCategoryTabs: 使用缓存数据，数量: ${memCache.size}")
            liveData.postValue(memCache)
            return liveData
        }

        Log.d(TAG, "queryCategoryTabs: 缓存为空，开始网络请求")
        ApiFactory.create(HomeApi::class.java)
            .queryTabList().enqueue(object : HiCallback<List<TabCategory>> {
                override fun onSuccess(response: HiResponse<List<TabCategory>>) {
                    Log.d(TAG, "queryCategoryTabs onSuccess: response.successful()=${response.successful()}, response.code=${response.code}")
                    val data = response.data
                    Log.d(TAG, "queryCategoryTabs onSuccess: 返回数据: $data")
                    if (response.successful() && data != null) {
                        Log.d(TAG, "queryCategoryTabs onSuccess: 数据有效，数量: ${data.size}")
                        liveData.value = data
                        savedState.set("categoryTabs", data)
                        Log.d(TAG, "queryCategoryTabs onSuccess: 数据已保存到缓存")
                    } else {
                        Log.e(TAG, "queryCategoryTabs onSuccess: 数据无效或为空")
                    }
                }

                override fun onFailed(throwable: Throwable) {
                    Log.e(TAG, "queryCategoryTabs onFailed: 网络请求失败", throwable)
                }
            })
        return liveData
    }


    fun queryTabCategoryList(
        categoryId: String?,
        pageIndex: Int,
        cacheStrategy: Int
    ): LiveData<HomeModel?> {
        Log.d(TAG, "queryTabCategoryList: categoryId=$categoryId, pageIndex=$pageIndex, cacheStrategy=$cacheStrategy")
        val liveData = MutableLiveData<HomeModel?>()

        val memCache = savedState.get<HomeModel>("categoryList")
        Log.d(TAG, "queryTabCategoryList: 从缓存获取数据: $memCache")
        //只有是第一次加载时  才需要从内存中取
        if (memCache != null && pageIndex == 1 && cacheStrategy == CacheStrategy.CACHE_FIRST) {
            Log.d(TAG, "queryTabCategoryList: 使用缓存数据")
            liveData.postValue(memCache)
            return liveData
        }

        Log.d(TAG, "queryTabCategoryList: 开始网络请求")
        ApiFactory.create(HomeApi::class.java)
            .queryTabCategoryList(cacheStrategy, categoryId!!, pageIndex, 10)
            .enqueue(object : HiCallback<HomeModel> {
                override fun onSuccess(response: HiResponse<HomeModel>) {
                    Log.d(TAG, "queryTabCategoryList onSuccess: response.successful()=${response.successful()}, response.code=${response.code}")
                    val data = response.data;
                    Log.d(TAG, "queryTabCategoryList onSuccess: 返回数据: $data")
                    if (response.successful() && data != null) {
                        Log.d(TAG, "queryTabCategoryList onSuccess: 数据有效，商品数量: ${data.goodsList?.size}")
                        //一次缓存数据，一次接口数据
                        liveData.value = data
                        //只有在刷新的时候，且不是本地缓存的数据 才存储到内容中
                        if (cacheStrategy != CacheStrategy.NET_ONLY && response.code == HiResponse.SUCCESS) {
                            savedState.set("categoryList", data)
                            Log.d(TAG, "queryTabCategoryList onSuccess: 数据已保存到缓存")
                        }
                    } else {
                        Log.e(TAG, "queryTabCategoryList onSuccess: 数据无效或为空")
                        liveData.postValue(null)
                    }
                }

                override fun onFailed(throwable: Throwable) {
                    Log.e(TAG, "queryTabCategoryList onFailed: 网络请求失败", throwable)
                    liveData.postValue(null)
                }
            })

        return liveData
    }
}