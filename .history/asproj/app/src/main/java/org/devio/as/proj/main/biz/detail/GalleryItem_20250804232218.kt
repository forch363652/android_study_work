package org.devio.`as`.proj.main.biz.detail

import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.view.ViewCompat
import androidx.recyclerview.widget.RecyclerView
import org.devio.`as`.proj.common.ui.view.loadUrl
import org.devio.`as`.proj.main.model.SliderImage
import org.devio.hi.ui.item.HiDataItem
import org.devio.hi.ui.item.HiViewHolder
/**
 * @description: 商品详情页展示商品相册图片
 * @author: forchan
 * @date: 2025/7/23 13:58
 */
class GalleryItem(val sliderImage: SliderImage) : HiDataItem<SliderImage, HiViewHolder>() {
    private var parentWidth: Int = 0
    override fun onBindData(holder: HiViewHolder, position: Int) {
        val imageView = holder.itemView as ImageView
        if (!sliderImage.url.isNullOrEmpty()) {
            //需要 拿到图片加载后的回调，根据图片的宽高，等比计算出图片的宽高
            //涉及到了关于回调的语法糖知识
            imageView.loadUrl(sliderImage.url) {
                val intrinsicWidth = it.intrinsicWidth
                val intrinsicHeight = it.intrinsicHeight
                
                // 添加安全检查，避免除零错误和异常尺寸
                if (intrinsicWidth <= 0 || intrinsicHeight <= 0 || parentWidth <= 0) {
                    // 如果图片尺寸异常，使用默认的正方形尺寸
                    val params = imageView.layoutParams ?: RecyclerView.LayoutParams(
                        parentWidth,
                        parentWidth // 使用正方形
                    )
                    params.width = parentWidth
                    params.height = parentWidth
                    imageView.layoutParams = params
                    return@loadUrl
                }
                
                val params = imageView.layoutParams ?: RecyclerView.LayoutParams(
                    parentWidth,
                    RecyclerView.LayoutParams.WRAP_CONTENT
                )
                params.width = parentWidth
                //这个计算高度的公式是用来保持图片的宽高比，并根据指定宽度计算出对应的高度，让我来详细解释：
                try {
                    params.height = (intrinsicHeight * parentWidth / intrinsicWidth.toFloat()).toInt()
                    // 限制最大高度，避免异常大的图片
                    if (params.height > parentWidth * 3) {
                        params.height = parentWidth * 3
                    }
                } catch (e: Exception) {
                    // 如果计算出错，使用默认高度
                    params.height = parentWidth
                }
                imageView.layoutParams = params
                ViewCompat.setBackground(imageView,it)
            }
            //展位图
            //需要拿到图片加载后的回调
            //根据图片的宽高的值，等会计算imageView的宽高
        }
    }


    /**
     * @description:
     * scaleType 值
     * 描述
     * CENTER
     * 图片居中显示，不缩放。如果图片大于 ImageView，则显示图片的中间部分，超出部分被裁剪。
     * CENTER_CROP
     * 图片居中，并按比例缩放，使图片完全覆盖 ImageView，超出部分被裁剪。适合用于背景图、头像等场景。
     * CENTER_INSIDE
     * 图片居中显示，并按比例缩放，确保图片完全显示在 ImageView 内，可能留白。
     * FIT_CENTER
     * 按比例缩放图片，使图片宽度或高度等于 ImageView 的宽度或高度，图片居中显示。
     * FIT_START
     * 按比例缩放图片，使图片宽度或高度等于 ImageView 的宽度或高度，图片左上角对齐。
     * FIT_END
     * 按比例缩放图片，使图片宽度或高度等于 ImageView 的宽度或高度，图片右下角对齐。
     * FIT_XY
     * 拉伸图片填充整个 ImageView，不保持图片比例。可能会导致图片变形。
     * MATRIX
     * 使用 ImageView.setImageMatrix(Matrix) 设置的矩阵来显示图片，适用于自定义缩放、平移等操作。
     * @author: forchan
     * @date: 2025/7/23 14:07
     */
    override fun getItemView(parent: ViewGroup): View? {
        val imageView = ImageView(parent.context)
        //设置缩放模式
        imageView.scaleType = ImageView.ScaleType.CENTER_CROP
        imageView.setBackgroundColor(Color.WHITE)
        return imageView
    }

    /**
     * @description:  item视图附加到窗口时的处理
     * @author: forchan
     * @date: 2025/7/23 17:03
     */
    override fun onViewAttachedToWindow(holder: HiViewHolder) {
        //提前给imageView预设一个高度值，等于parent的宽度
        parentWidth = (holder.itemView.parent as ViewGroup).measuredWidth
        val params = holder.itemView.layoutParams
        if (params.width != parentWidth) {
            params.width = parentWidth
            params.height = parentWidth //// 设置为正方形
            holder.itemView.layoutParams = params
        }
    }
}