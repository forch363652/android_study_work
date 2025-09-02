package org.devio.`as`.proj.main.fragment.home

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.SparseArray
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.viewpager.widget.PagerAdapter
import androidx.viewpager.widget.ViewPager
import kotlinx.android.synthetic.main.fragment_home.*
import org.devio.`as`.proj.common.ui.component.HiBaseFragment
import org.devio.`as`.proj.main.R
import org.devio.`as`.proj.main.databinding.FragmentHomeBinding
import org.devio.`as`.proj.main.http.ApiFactory
import org.devio.`as`.proj.main.http.api.HomeApi
import org.devio.`as`.proj.main.model.TabCategory
import org.devio.hi.library.restful.HiCallback
import org.devio.hi.library.restful.HiResponse
import org.devio.hi.library.util.HiDisplayUtil
import org.devio.hi.ui.search.HiSearchView
import org.devio.hi.ui.tab.bottom.HiTabBottomLayout
import org.devio.hi.ui.tab.common.IHiTabLayout.OnTabSelectedListener
import org.devio.hi.ui.tab.top.HiTabTopInfo

class HomePageFragment : HiBaseFragment() {
    private var _binding: FragmentHomeBinding?=null
    private val  binding get() = _binding!!

    private var topTabSelectIndex: Int = 0
    private val DEFAULT_SELECT_INDEX: Int = 0

    override fun getLayoutId(): Int {
        return R.layout.fragment_home
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    @SuppressLint("UseRequireInsteadOfGet")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        HiTabBottomLayout.clipBottomPadding(view_pager)
        val viewModel = ViewModelProvider(this)[HomeViewModel::class.java]
        viewModel.queryCategoryTabs().observe(viewLifecycleOwner, Observer{
            it?.let {
                updateUI(it)
            }
        })

//        binding.navigationBar?.setNavListener(View.OnClickListener{
//            activity?.finish()
//        })
//
//        binding.navigationBar?.setTitle("xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx")
//        binding.navigationBar?.addRightTextButton("111",View.generateViewId())
//        binding.navigationBar?.addRightTextButton("222",View.generateViewId())
        binding.navigationBar.setNavListener(View.OnClickListener {})
        binding.navigationBar.addRightTextButton("搜索",View.generateViewId())

        val searchView = HiSearchView(context!!)
        searchView.layoutParams = ViewGroup.LayoutParams(-1, HiDisplayUtil.dp2px(40f))
        searchView.postDelayed(Runnable {
            searchView.setKeyWord("iphone",View.OnClickListener{})
        },2000)
        searchView.setHintText("搜索你想要的物品¥")
        
        // 【重要】设置清除按钮点击监听器
        searchView.setClearIconClickListener(View.OnClickListener {
            // 清除按钮被点击时的回调，可以在这里添加额外逻辑
            // 比如：清空搜索历史、重置搜索状态等
        })
        
        binding.navigationBar.setCenterView(searchView)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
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
             * @description:需要判断刷新前后，两次fragment的在viewpaper中的位置，有没有改变,如果改变了，，如果改变了PagerAdapter.POSITION_NONE，否则返回POSITION_UNCHANGED
             * 是为了避免缓存数据 和接口数据饿返回的顶部导航栏 数据一样的情况，导致页面的fragment会被先detach，然后attach，在attacg,重复执行生命周期
             * 同时还能兼顾 缓存数据反悔的顶部导航数据栏和接口返回的数据不一致的情况
             * @author: forchan
             * @date: 2025/7/5 14:39
             */
            //这样我就拿到了刷新之前的该位置对应的fragment对象
            val indexOfValue = fragments.indexOfValue(`object` as Fragment)
            val fragment = getItem(indexOfValue)
            /**
             * @description: 如果是同个对象说明，刷新前和刷新后的数据是同一个对象，那么就直接返回
             * @author: forchan
             * @date: 2025/7/5 15:08
             */
            return if (fragment == `object`) PagerAdapter.POSITION_UNCHANGED else return PagerAdapter.POSITION_NONE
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