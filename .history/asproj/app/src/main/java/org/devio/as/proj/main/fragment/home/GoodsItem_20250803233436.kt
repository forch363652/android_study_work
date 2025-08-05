package org.devio.`as`.proj.main.fragment.home

import android.content.Context
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.view.LayoutInflater.from
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.RecyclerView
import kotlinx.android.synthetic.main.layout_home_goods_list_item1.*
import kotlinx.android.synthetic.main.layout_home_goods_list_item1.view.*
import kotlinx.android.synthetic.main.layout_home_goods_list_item1.view.item_image
import kotlinx.android.synthetic.main.layout_home_goods_list_item1.view.item_title
import org.devio.`as`.proj.common.ui.view.loadUrl
import org.devio.`as`.proj.main.R
import org.devio.`as`.proj.main.BR
import org.devio.`as`.proj.main.model.GoodsModel
import org.devio.`as`.proj.main.model.selectPrice
import org.devio.`as`.proj.main.route.HiRoute
import org.devio.hi.library.util.HiDisplayUtil
import org.devio.hi.ui.item.HiAdapter
import org.devio.hi.ui.item.HiDataItem
import org.devio.hi.ui.item.HiViewHolder

open class GoodsItem(val goodsModel: GoodsModel, val hotTab: Boolean) :
    HiDataItem<GoodsModel, GoodsItem.GoodsItemHolder>(goodsModel) {
    companion object{
        private const val TAG ="GoodsItemxxx"
    }
    val MAX_TAG_SIZE = 3

    override fun onBindData(holder: GoodsItem.GoodsItemHolder, position: Int) {
        Log.d("GoodsItem", "onBindData: position=$position, sliderImage=${goodsModel.sliderImage}")

        val context = holder.itemView.context
        Log.d(TAG, "onBindData: position=$position, goodsId=${goodsModel.goodsId}")

        // 使用DataBinding设置数据
        holder.binding.setVariable(BR.goodsModel, goodsModel)
        Log.d(TAG, "onBindData: setVariable completed for goodsId=${goodsModel.goodsId}")

        // 标签处理
        val itemLabelContainer = holder.item_label_container
        if (itemLabelContainer != null) {
            if (!TextUtils.isEmpty(goodsModel.tags)) {
                itemLabelContainer.visibility = View.VISIBLE
                val split = goodsModel.tags?.split(" ")
                Log.d(TAG, "onBindData: tags=${goodsModel.tags}, splitSize=${split?.size}")

                for (index in split?.indices!!) {
                    val childCount = itemLabelContainer.childCount
                    if (index > MAX_TAG_SIZE - 1) {
                        for (index in childCount - 1 downTo MAX_TAG_SIZE - 1) {
                            itemLabelContainer.removeViewAt(index)
                        }
                        break
                    }

                    val labelView: TextView = if (index > childCount - 1) {
                        val view = createLabelView(context, index != 0)
                        itemLabelContainer.addView(view)
                        view
                    } else {
                        itemLabelContainer.getChildAt(index) as TextView
                    }
                    labelView.text = split?.get(index)
                    Log.d(TAG, "onBindData: set label text=${split?.get(index)} at index=$index")
                }
            } else {
                itemLabelContainer.visibility = View.GONE
                Log.d(TAG, "onBindData: no tags, hide container")
            }
        }

        if (!hotTab) {
            val margin = HiDisplayUtil.dp2px(2f)
            val params = holder.itemView.layoutParams as RecyclerView.LayoutParams
            val parentLeft = hiAdapter?.getAttachRecyclerView()?.left ?: 0
            val parentPaddingLeft = hiAdapter?.getAttachRecyclerView()?.paddingLeft ?: 0
            val itemLeft = holder.itemView.left
            if (itemLeft == (parentLeft + parentPaddingLeft)) {
                params.rightMargin = margin
            } else {
                params.leftMargin = margin
            }
            holder.itemView.layoutParams = params
            Log.d(TAG, "onBindData: set item margins for non-hotTab")
        }

        // 添加绑定事件
        holder.itemView.setOnClickListener {
            Log.d(TAG, "onBindData: item clicked, goodsId=${goodsModel.goodsId}")
            val bundle = Bundle().apply {
                putString("goodsId", goodsModel.goodsId ?: "")
                putParcelable("goodsModel", goodsModel)
            }
            HiRoute.startActivity(context, bundle, HiRoute.Destination.DETAIL_MAIN)
        }

        Log.d(TAG, "onBindData: completed for position=$position")
    }

    private fun createLabelView(context: Context, withLeftMargin: Boolean): TextView {
        Log.d(TAG, "createLabelView: withLeftMargin=$withLeftMargin")
        val labelView = TextView(context)
        labelView.setTextColor(ContextCompat.getColor(context, R.color.color_e75))
        labelView.setBackgroundResource(R.drawable.shape_goods_label)
        labelView.textSize = 11f
        labelView.gravity = Gravity.CENTER
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            HiDisplayUtil.dp2px(16f)
        )
        params.leftMargin = if (withLeftMargin) HiDisplayUtil.dp2px(5f) else 0
        labelView.layoutParams = params
        return labelView
    }

    override fun onCreateViewHolder(parent: ViewGroup): GoodsItemHolder? {
        Log.d(TAG, "onCreateViewHolder: hotTab=$hotTab")
        val inflater = from(parent.context)
        val binding = DataBindingUtil.inflate<ViewDataBinding>(inflater, getItemLayoutRes(), parent, false)
        Log.d(TAG, "onCreateViewHolder: inflate layout completed")
        return GoodsItemHolder(binding)
    }

    override fun getItemLayoutRes(): Int {
        val layoutRes = if (hotTab) R.layout.layout_home_goods_list_item1 else R.layout.layout_home_goods_list_item2
        Log.d(TAG, "getItemLayoutRes: hotTab=$hotTab, layoutRes=$layoutRes")
        return layoutRes
    }

    override fun getSpanSize(): Int {
        val spanSize = if (hotTab) super.getSpanSize() else 1
        Log.d(TAG, "getSpanSize: hotTab=$hotTab, spanSize=$spanSize")
        return spanSize
    }

    inner class GoodsItemHolder(val binding: ViewDataBinding): HiViewHolder(binding.root){
        init {
            Log.d(TAG, "GoodsItemHolder: initialized")
        }
    }
}
