package org.devio.`as`.proj.main.decorator

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.AttributeSet
import android.util.Log
import android.util.SparseArray
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.CheckedTextView
import androidx.appcompat.app.AppCompatDialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager.widget.PagerAdapter
import androidx.viewpager.widget.ViewPager
import org.devio.`as`.proj.main.databinding.DialogCitySelectorBinding
import org.devio.hi.library.util.HiDisplayUtil
import org.devio.hi.library.util.HiRes
import org.devio.hi.ui.cityselector.Province
import org.devio.hi.ui.tab.top.HiTabTopInfo
import org.devio.`as`.proj.main.R
import org.devio.`as`.proj.main.databinding.DialogCitySelectorListItemBinding
import org.devio.hi.ui.cityselector.City
import org.devio.hi.ui.cityselector.District
import org.devio.hi.ui.cityselector.TYPE_CITY
import org.devio.hi.ui.cityselector.TYPE_DISTRICT
import org.devio.hi.ui.cityselector.TYPE_PROVINCE
import org.devio.hi.ui.item.HiViewHolder
import org.devio.hi.ui.search.AttrsParse

/**
 * @description: 城市选择器组件面板$
 * @author: $
 * @date: $ $
 */
class CitySelectorDialogFragment : AppCompatDialogFragment() {

    //用来记录我们本次，或者是之前它已经选择过一次了，现在它又传递了过来
    //province 包含了已经选择的省 市 区
    private var citySelectListener: onCitySelectListener? = null
    private var province: Province? = null
    private var dataSets: List<Province>? = null
    private val defaultColor = HiRes.getColor(R.color.color_333)
    private val selectedColor = HiRes.getColor(R.color.color_dd2)
    private val pleasePickStr = HiRes.getString(R.string.city_selector_tab_hint)
    private var topTabSelectIndex = 0
    private var _binding: DialogCitySelectorBinding? = null
    private val binding get() = _binding!!




    companion object {
        private const val KEY_PARAMS_DATA_SET = "key_data_set"
        private const val KEY_PARAMS_DATA_SELECT = "key_data_select"
        private const val TAB_CITY = 1
        private const val TAB_PROVINCE = 0
        private const val TAB_DISTRICT = 2

        @SuppressLint("LongLogTag")
        fun newInstance(province: Province?, list: List<Province>): CitySelectorDialogFragment {
            val args = Bundle()
            args.putParcelable(KEY_PARAMS_DATA_SELECT, province)
            args.putParcelableArrayList(KEY_PARAMS_DATA_SET, ArrayList(list))
            Log.i("CitySelectorDialogFragmentxxx","list: $list province: $province")
            val fragment = CitySelectorDialogFragment()
            fragment.arguments = args
            return fragment
        }
    }

    //创建适配器
    inner class CityPagerAdapter(private val itemClickCallback: (Int, District) -> Unit) :
        PagerAdapter() {
        private val views = SparseArray<CityListView>(3)
        override fun instantiateItem(container: ViewGroup, position: Int): Any {
            //todo: 1、需要完成对应页面的view的创建
            val view = views.get(position) ?: CityListView(container.context)
            views.put(position, view)   //把页面的position和 view绑定关联
            //todo: 2、给这个view设定数据，这个数据怎么来 position =0 省份页面
            //todo: 3、找出每一个页面的 position = 0 获取省份数据
            val select: District?
            val list = when (position) {
                TAB_PROVINCE -> {
                    select = province   //如果还未选择过，自然是没有，如果选择过了province就不为空了，就是选择页的选中项了
                    dataSets
                }

                TAB_CITY -> {
                    select = province!!.selectCity
                    province!!.cities
                }

                TAB_DISTRICT -> {
                    select = province!!.selectDistrict
                    province!!.selectCity!!.districts
                }

                else -> throw IllegalStateException("pageCount must be less than ${views.size()}")
            }
            view.setData(select, list) { selectDistrict ->
                if (binding.viewPager.currentItem != position) return@setData
                //回调页面的下标
                itemClickCallback(position, selectDistrict)
            }
            if (view.parent == null) {
                container.addView(view)
            }
            return view

        }

        override fun destroyItem(container: ViewGroup, position: Int, `object`: Any) {
            container.removeView(views[position])
        }

        override fun getItemPosition(`object`: Any): Int {
            //需要根据object，其实就是instantiateItem返回的值 也就是cityListView
            //来判断它是第几个页面
            return if (views.indexOfValue(`object` as CityListView?) > 0) POSITION_NONE else POSITION_UNCHANGED
        }

        //返回的Item需要和标签个数绑定
        override fun getCount(): Int {
            return topTabs.size
        }

        override fun isViewFromObject(
            view: View,
            `object`: Any
        ): Boolean {
            return view == `object`
        }

    }

    inner class CityListView @JvmOverloads constructor(
        context: Context, attrs: AttributeSet? = null, defStyleAttrs: Int = 0
    ) : RecyclerView(context, attrs, defStyleAttrs) {
        private var lastSelectDistrict: District? = null
        private var districtList = ArrayList<District>()
        private var lastSelectIndex = -1
        private var currentSelectIndex = -1
        private var onItemClick: (District) -> Unit = {}
        fun setData(
            select: District?,
            list: List<District>?,
            onItemClick: (District) -> Unit
        ) {
            this.onItemClick = onItemClick
            if (list.isNullOrEmpty()) return
            lastSelectIndex = -1
            currentSelectIndex = -1
            //保存之前选择的区域的位置
            lastSelectDistrict = select
            districtList.clear()
            districtList.addAll(list)
            //刷新一下recycleView
            //注意: 这里不能用notifyDataSetChanged因为recyclerView在布局阶段或者滑动阶段，不可以调用notifyDataSetChanged
            //这不是必现的，经过我们的测试，是在viewPager刷新的时候，新增了页面，新创建了recycleView,
            // 由于recycleView还没有布局完成，如果强行调用notifyDataSetChanged就会抛出异常了
            post {
                adapter?.notifyDataSetChanged()
            }
        }

        init {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
            adapter = object : RecyclerView.Adapter<HiViewHolder>() {
                override fun onCreateViewHolder(
                    parent: ViewGroup,
                    viewType: Int
                ): HiViewHolder {
                    return HiViewHolder(
                        LayoutInflater.from(parent.context)
                            .inflate(R.layout.dialog_city_selector_list_item, parent, false)
                    )
                }

                override fun onBindViewHolder(
                    holder: HiViewHolder,
                    @SuppressLint("RecyclerView") position: Int
                ) {
                    val checkedTextView = holder.findViewById<CheckedTextView>(R.id.title)
                    val district = districtList[position]
                    checkedTextView?.text = district.districtName
                    holder.itemView.setOnClickListener{
                        lastSelectDistrict = district
                        currentSelectIndex = position
                        notifyItemChanged(lastSelectIndex)
                        notifyItemChanged(position)
                    }
                    //点击之后触发刷新，说明当前的item是本次选中项
                     if (currentSelectIndex == position && currentSelectIndex != lastSelectIndex){
                         //把选中的回传出去
                        onItemClick(district)
                     }

                    //首次进入或者点击之后刷新Item状态的正确性
                    if (lastSelectDistrict?.id == district.id){
                        //更新currentSelectIndex的值
                        currentSelectIndex = position
                        lastSelectIndex = position
                    }
                    //改变item的状态了
                    checkedTextView?.isChecked = currentSelectIndex == position
//                    checkTextView.text = district.name

                }

                override fun getItemCount(): Int {
                    return districtList.size
                }

            }
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = DialogCitySelectorBinding.inflate(inflater, container, false)
        val window = dialog?.window
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        //高度占据屏幕的60%
        window?.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            (HiDisplayUtil.getDisplayHeightInPx(inflater.context) * 0.6f).toInt()
        )

        window?.setGravity(Gravity.BOTTOM)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.close.setOnClickListener {
            dismiss()
        }
        this.province = arguments?.getParcelable<Province>(KEY_PARAMS_DATA_SELECT) ?: Province()
        //获取已经拿到的城市集合
        this.dataSets = arguments?.getParcelableArrayList(KEY_PARAMS_DATA_SET) ?: ArrayList()
        //必定不能为空，为空抛出异常
        requireNotNull(dataSets) {
            "params datasets cannot be none"
        }

        refreshTabLayoutCount()
        binding.tabLayout.addTabSelectedChangeListener { index, preInfo, nextInfo ->
            //tabLayout选中的是第二个,viewPaper 可能还处于第一个，则同步viewPager，则同步viewPaper的页选中项
            if (binding.viewPager.currentItem != index) {
                binding.viewPager.setCurrentItem(index, false)
            }
        }
        //设置addOnPageChangeListener  页面滑动选中后的事件
        binding.viewPager.addOnPageChangeListener(object : ViewPager.SimpleOnPageChangeListener() {
            override fun onPageSelected(position: Int) {
                //更新TabLayout
                if (position != topTabSelectIndex) {
                    //去通知topTabLayout进行标签的切换
                    binding.tabLayout.defaultSelected(topTabs[position])
                    topTabSelectIndex = position
                }
            }
        })

        binding.viewPager.adapter = CityPagerAdapter { tabIndex, selectDistrict ->
            //tabIndex代表的是哪一个列表发生了点击事件


            //selectDistrict是代表该页面选中的数据对象(省市区)
            when (selectDistrict.type) {
                //说明是省发生了点击
                TYPE_PROVINCE -> {
                    province = selectDistrict as Province
                }

                TYPE_CITY -> {
                    province?.selectCity = selectDistrict as City
                }

                TYPE_DISTRICT -> {
                    province?.selectDistrict = selectDistrict
                }

            }

            //如果说本次选中的数据对象的type类型不是区的类型，
            if (!selectDistrict.type.equals(TYPE_DISTRICT)) {
                refreshTabLayoutCount()
            } else {
                citySelectListener?.onCitySelect(province!!)
                dismiss()
            }
        }

    }


    //根据province 更新tabLayout标签的数量
    //province 来源的方式 1、拉起选择器的时候，传递过来的
    //province--->本次拉起选择器的每一次选择，都会记录到Province里面
    //每次选择都会调用该方法更新tabLayout标签的数量
    private val topTabs = mutableListOf<HiTabTopInfo<Int>>()
    private fun refreshTabLayoutCount() {
        topTabs.clear()
        //要不要给添加一个请选择的标签
        var addPleasePickTab = true

        //构建省tab栏
        if (!province?.id.isNullOrEmpty()) {
            topTabs.add(newTabTopInfo(province!!.districtName))
        }


        //构建市的tab栏
        if (province?.selectCity != null) {
            topTabs.add(newTabTopInfo(province?.selectCity?.districtName))
        }

        //构建区的tab栏
        if (province?.selectDistrict != null) {
            topTabs.add(newTabTopInfo(province?.selectDistrict?.districtName))
            addPleasePickTab = false
        }

        if (addPleasePickTab) {
            topTabs.add(newTabTopInfo(pleasePickStr))
        }
        binding.viewPager.adapter?.notifyDataSetChanged()
        //为什么这里需要用 post?因为notifyDataSetChanged()是异步的，并不能立即刷新。inflateInfo()和setTabs()是同步的，
        // 所以要等notifyDataSetChanged()执行完毕，再执行inflateInfo()和setTabs()
        //如果
        binding.tabLayout.post {
            binding.tabLayout.inflateInfo(topTabs as List<HiTabTopInfo<*>>)
            //场景是 addPleasePickTab = true,省市区还没有选择完，此时需要选择最后一个tab
            //addPleasePickTab = false ，省市区都已经选择完了，就发生在第二次进入
            binding.tabLayout.defaultSelected(topTabs[if (addPleasePickTab) topTabs.size - 1 else 0])

        }

    }

    private fun newTabTopInfo(districtName: String?) =
        HiTabTopInfo(districtName, defaultColor, selectedColor)

    fun setCitySelectListener(listener: onCitySelectListener) {
        this.citySelectListener = listener
    }

    interface onCitySelectListener {
        fun onCitySelect(province: Province)
    }

}


