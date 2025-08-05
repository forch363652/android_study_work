package org.devio.`as`.proj.main.fragment.home

import android.os.Bundle
import android.util.SparseArray
import android.view.View
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.SavedStateViewModelFactory
import androidx.viewpager.widget.PagerAdapter
import androidx.viewpager.widget.ViewPager
import androidx.fragment.app.viewModels
import kotlinx.android.synthetic.main.fragment_home.*
import org.devio.`as`.proj.common.ui.component.HiBaseFragment
import org.devio.`as`.proj.main.R
import org.devio.`as`.proj.main.http.ApiFactory
import org.devio.`as`.proj.main.http.api.HomeApi
import org.devio.`as`.proj.main.model.TabCategory
import org.devio.hi.library.restful.HiCallback
import org.devio.hi.library.restful.HiResponse
import org.devio.hi.ui.tab.bottom.HiTabBottomLayout
import org.devio.hi.ui.tab.common.IHiTabLayout
import org.devio.hi.ui.tab.common.IHiTabLayout.OnTabSelectedListener
import org.devio.hi.ui.tab.top.HiTabTopInfo

class HomePageFragment : HiBaseFragment() {
    private var topTabSelectIndex: Int = 0
    private val DEFAULT_SELECT_INDEX: Int = 0
    
    // 使用传统方式创建 ViewModel，提供 SavedStateViewModelFactory
    private val viewModel: HomeViewModel by lazy {
        ViewModelProvider(
            this,
            SavedStateViewModelFactory(requireActivity().application, this)
        ).get(HomeViewModel::class.java)
    }

    override fun getLayoutId(): Int {
        return R.layout.fragment_home
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        HiTabBottomLayout.clipBottomPadding(view_pager)
        // 删除这行：val viewModel = ViewModelProvider(this).get(HomeViewModel::class.java)

        viewModel.queryCategoryTabs().observe(viewLifecycleOwner, Observer{
            it?.let {
                updateUI(it)
            }
        })
    }

    private fun queryTabList() {

        ApiFactory.create(HomeApi::class.java)
            .queryTabList().enqueue(object : HiCallback<List<TabCategory>> {
                override fun onSuccess(response: HiResponse<List<TabCategory>>) {
                    val data = response.data
                    if (response.successful() && data != null) {
                        //一次是缓存数据，一次是接口数据
                        updateUI(data)
                    }
                }

                override fun onFailed(throwable: Throwable) {

                }
            })
    }

    private val onTabSelectedListener =
        OnTabSelectedListener<HiTabTopInfo<*>> { index, prevInfo, nextInfo ->
            //点击之后选中的那个下标
            if (view_pager.currentItem != index) {
                view_pager.setCurrentItem(index, false)
            }
        }

    private fun updateUI(data: List<TabCategory>) {
        //需要小心处理  ---viewmodel+livedata
        if (!isAlive) return

        val topTabs = mutableListOf<HiTabTopInfo<Int>>()
        data.forEachIndexed { index, tabCategory ->
            val defaultColor = ContextCompat.getColor(context!!, R.color.color_333)
            val selectColor = ContextCompat.getColor(context!!, R.color.color_dd2)
            val tabTopInfo = HiTabTopInfo<Int>(tabCategory.categoryName, defaultColor, selectColor)

            topTabs.add(tabTopInfo)
        }

        val viewPager = view_pager
        val topTabLayout = top_tab_layout
        topTabLayout.inflateInfo(topTabs as List<HiTabTopInfo<*>>)
        topTabLayout.defaultSelected(topTabs[DEFAULT_SELECT_INDEX])
        topTabLayout.addTabSelectedChangeListener(onTabSelectedListener)
        if (viewPager.adapter == null) {
            viewPager.adapter = HomePagerAdapter(
                childFragmentManager,
                FragmentPagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT
            )
            viewPager.addOnPageChangeListener(object : ViewPager.SimpleOnPageChangeListener() {
                override fun onPageSelected(position: Int) {
                    //这个方法被触发有两种可能，第一种切换顶部tab  第二种 手动滑动翻页
                    //如果是 手动滑动翻页人

                    if (position != topTabSelectIndex) {
                        //去通知topTabLayout进行切换
                        topTabLayout.defaultSelected(topTabs[position])
                        topTabSelectIndex = position
                    }
                }
            })
        }
        (viewPager.adapter as HomePagerAdapter).update(data)
    }


    inner class HomePagerAdapter(fm: FragmentManager, behavior: Int) :
        FragmentPagerAdapter(fm, behavior) {
        val tabs = mutableListOf<TabCategory>()
        val fragments = SparseArray<Fragment>(tabs.size)
        override fun getItem(position: Int): Fragment {
            var categoryId = tabs[position].categoryId
            var categoryIdkey = categoryId.toInt()
            var fragment = fragments.get(categoryIdkey, null)
            if (fragment == null) {
                fragment = HomeTabFragment.newInstance(tabs[position].categoryId)
                fragments.put(categoryIdkey, fragment)
            }
            return fragment
        }

        override fun getCount(): Int {
            return tabs.size
        }

        override fun getItemPosition(`object`: Any): Int {
            /**
             * 简化Fragment复用逻辑：
             * 检查当前Fragment的categoryId是否仍然存在于新的tabs列表中
             * 如果存在且位置未变，则复用；否则重建
             */
            val fragment = `object` as Fragment
            val homeTabFragment = fragment as? HomeTabFragment ?: return PagerAdapter.POSITION_NONE
            
            // 获取Fragment的categoryId（通过arguments获取）
            val fragmentCategoryId = homeTabFragment.arguments?.getString("categoryId")
            
            // 检查这个categoryId是否还存在于新的tabs中
            val newPosition = tabs.indexOfFirst { it.categoryId == fragmentCategoryId }
            
            return if (newPosition >= 0) {
                // categoryId仍存在，检查位置是否改变
                val oldPosition = fragments.indexOfValue(fragment)
                if (oldPosition == newPosition) {
                    PagerAdapter.POSITION_UNCHANGED
                } else {
                    PagerAdapter.POSITION_NONE  // 位置改变，需要重建
                }
            } else {
                PagerAdapter.POSITION_NONE  // categoryId不存在，需要重建
            }
        }

        override fun getItemId(position: Int): Long {
            return  tabs[position].categoryId.toLong()
        }

        /**
         * @description: 把新的数据传递进来
         * @author: forchan
         * @date: 2025/7/5 14:10
         */
        fun update(list: List<TabCategory>) {
            tabs.clear()
            tabs.addAll(list)
            notifyDataSetChanged()
        }
    }
}