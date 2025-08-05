package org.devio.`as`.proj.main.fragment.home

import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.View
import androidx.lifecycle.Observer
import androidx.lifecycle.SavedStateViewModelFactory
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.devio.`as`.proj.common.ui.component.HiAbsListFragment
import org.devio.`as`.proj.main.http.ApiFactory
import org.devio.`as`.proj.main.http.api.HomeApi
import org.devio.`as`.proj.main.model.HomeModel
import org.devio.hi.library.restful.HiCallback
import org.devio.hi.library.restful.HiResponse
import org.devio.hi.library.restful.annotation.CacheStrategy
import org.devio.hi.ui.item.HiDataItem
import org.devio.as.proj.main.fragment.home.BannerItem
import org.devio.as.proj.main.fragment.home.GridItem
import org.devio.as.proj.main.fragment.home.GoodsItem

class HomeTabFragment : HiAbsListFragment() {
    private lateinit var viewModel: HomeViewModel
    private var categoryId: String? = null
    val DEFAULT_HOT_TAB_CATEGORY_ID = "1"

    companion object {
        fun newInstance(categoryId: String): HomeTabFragment {
            val args = Bundle()
            args.putString("categoryId", categoryId)
            val fragment =
                HomeTabFragment()
            fragment.arguments = args
            return fragment
        }
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        categoryId = arguments?.getString("categoryId", DEFAULT_HOT_TAB_CATEGORY_ID)

        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this, SavedStateViewModelFactory(requireActivity().application, this, arguments ?: Bundle())).get(HomeViewModel::class.java)
        enableLoadMore { queryTabCategoryList(CacheStrategy.NET_ONLY) }
    }

    fun queryTabCategoryList(cacheStrategy: Int) {
        viewModel.queryTabCategoryList(categoryId, pageIndex, cacheStrategy)
            .observe(viewLifecycleOwner, Observer {
                if (it!= null){
                    Log.d("HomeTabFragmentxxxxxx","it: $it")
                    updateUI(it)
                }else{
                    finishRefresh(null)
                }
            })
    }

    override fun onRefresh() {
        super.onRefresh()

        queryTabCategoryList(CacheStrategy.NET_CACHE)
    }

    /**
     * @description: 这段代码根据 isHotTab 的值决定返回哪种布局管理器：
     * 如果 isHotTab 为 true，则调用父类的 createLayoutManager() 方法；
     * 如果为 false，则返回一个 GridLayoutManager，并设置为 2 列。
     * @author: forchan
     * @date: 2025/6/8 12:48
     */

    override fun createLayoutManager(): RecyclerView.LayoutManager {
        val isHotTab = TextUtils.equals(categoryId, DEFAULT_HOT_TAB_CATEGORY_ID)
        return if (isHotTab) super.createLayoutManager() else GridLayoutManager(context, 2)
    }

    private fun updateUI(data: HomeModel) {
        Log.d("HomeTabFragment", "updateUI: goodsList.size=${data.goodsList?.size}")
        if (!isAlive) return

        val dataItems = mutableListOf<HiDataItem<*, *>>()
        data.bannerList?.let {
            dataItems.add(BannerItem(data.bannerList))
        }

        data.subcategoryList?.let {
            dataItems.add(GridItem(data.subcategoryList))
        }

        data.goodsList?.forEachIndexed { index, goodsModel ->
            Log.d("HomeTabFragment", "updateUI: goods[$index] sliderImage=${goodsModel.sliderImage}")
            dataItems.add(
                GoodsItem(
                    goodsModel,
                    TextUtils.equals(categoryId, DEFAULT_HOT_TAB_CATEGORY_ID)
                )
            )
        }
        Log.d("HomeTabFragment", "updateUI: finishRefresh with ${dataItems.size} items")
        finishRefresh(dataItems)
    }
}