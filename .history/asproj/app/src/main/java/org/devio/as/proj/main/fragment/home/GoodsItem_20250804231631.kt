package org.devio.`as`.proj.main.fragment.home

import android.content.Context
import android.os.Bundle
import android.text.TextUtils
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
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
    val MAX_TAG_SIZE = 3
    override fun onBindData(holder: GoodsItem.GoodsItemHolder, position: Int) {

        val context = holder.itemView.context
//        holder.item_image.loadUrl(goodsModel.sliderImage)
//
//        holder.item_title.text = goodsModel.goodsName
//
//        holder.item_price.text = selectPrice(goodsModel.groupPrice, goodsModel.marketPrice)
//        holder.item_sale_desc.text = goodsModel.completedNumText

        holder.binding.setVariable(BR.goodsModel, goodsModel)
        val itemLabelContainer = holder.item_label_container
        if (itemLabelContainer != null) {
            if (!TextUtils.isEmpty(goodsModel.tags)) {
                itemLabelContainer.visibility = View.VISIBLE
                val split = goodsModel.tags?.split(" ")
                for (index in split?.indices!!) { //0...split.size-1
                    //0  ---3
                    val childCount = itemLabelContainer.childCount
                    if (index > MAX_TAG_SIZE - 1) {
                        //倒叙
                        for (index in childCount - 1 downTo MAX_TAG_SIZE - 1) {
                            // itemLabelContainer childcount =5
                            // 3，后面的两个都需要被删除
                            itemLabelContainer.removeViewAt(index)
                        }
                        break
                    }
                    //这里有个问题，有着一个服用的问题   5 ,4
                    //解决上下滑动复用的问题--重复创建的问题
                    val labelView: TextView = if (index > childCount - 1) {
                        val view = createLabelView(context, index != 0)
                        itemLabelContainer.addView(view)
                        view
                    } else {
                        itemLabelContainer.getChildAt(index) as TextView
                    }
                    labelView.text = split?.get(index)
                }
            } else {
                itemLabelContainer.visibility = View.GONE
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
        }
        //添加绑定事件
        holder.itemView.setOnClickListener {
            // 检查goodsId是否有效
            if (goodsModel.goodsId.isNullOrEmpty()) {
                // 可以显示错误提示或记录日志
                // Toast.makeText(context, "商品信息异常，无法查看详情", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            val bundle = Bundle().apply {
                putString("goodsId", goodsModel.goodsId!!)
                putParcelable("goodsModel", goodsModel) // key 保持为 "goodsModel"
            }
            HiRoute.startActivity(context, bundle, HiRoute.Destination.DETAIL_MAIN)
        }
    }

    private fun createLabelView(context: Context, withLeftMargin: Boolean): TextView {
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

    override fun getItemLayoutRes(): Int {
        return if (hotTab) R.layout.layout_home_goods_list_item1 else R.layout.layout_home_goods_list_item2
    }



    override fun onCreateViewHolder(parent: ViewGroup): GoodsItem.GoodsItemHolder? {
        val inflater = LayoutInflater.from(parent.context)
        val binding =
            DataBindingUtil.inflate<ViewDataBinding>(inflater, getItemLayoutRes(), parent, false)


       return GoodsItemHolder(binding)
    }

    override fun getSpanSize(): Int {
        return if (hotTab) super.getSpanSize() else 1
    }

    inner class GoodsItemHolder(val binding: ViewDataBinding) : HiViewHolder(binding.root) {

    }
}