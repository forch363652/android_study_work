package org.devio.`as`.proj.main.fragment.home

import android.os.Bundle
import android.text.TextUtils
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.SavedStateViewModelFactory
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
import kotlin.getValue

class HomeTabFragment : HiAbsListFragment() {
    // 使用传统方式创建 ViewModel，提供 SavedStateViewModelFactory
    private val viewModel: HomeViewModel by lazy {
        ViewModelProvider(
            this,
            SavedStateViewModelFactory(requireActivity().application, this)
        ).get(HomeViewModel::class.java)
    }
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
//        viewModel = ViewModelProvider(this)[HomeViewModel::class.java]
        enableLoadMore { queryTabCategoryList(CacheStrategy.NET_ONLY) }
        
        // 优化：只在首次加载时请求数据，避免重复请求
        if (savedInstanceState == null) {
            queryTabCategoryList(CacheStrategy.CACHE_FIRST)
        }
    }

    private fun queryTabCategoryList(cacheStrategy: Int) {
        // 优化：确保Observer不会重复添加
        viewModel.queryTabCategoryList(categoryId, pageIndex, cacheStrategy).observe(viewLifecycleOwner) { homeModel ->
            if (homeModel != null) {
                updateUI(homeModel)
            } else {
                finishRefresh(null)
            }
        }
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
        val isHotTab  = TextUtils.equals(categoryId, DEFAULT_HOT_TAB_CATEGORY_ID)
        return if (isHotTab) super.createLayoutManager() else GridLayoutManager(context, 2)
    }


    private fun updateUI(data: HomeModel) {
        if (!isAlive) return

        val dataItems = mutableListOf<HiDataItem<*, *>>()
        data.bannerList?.let {
            dataItems.add(BannerItem(data.bannerList))
        }

        data.subcategoryList?.let {
            dataItems.add(GridItem(data.subcategoryList))
        }

        data.goodsList?.forEachIndexed { index, goodsModel ->
            dataItems.add(
                GoodsItem(
                    goodsModel,
                    TextUtils.equals(categoryId, DEFAULT_HOT_TAB_CATEGORY_ID)
                )
            )
        }
        finishRefresh(dataItems)
    }
}