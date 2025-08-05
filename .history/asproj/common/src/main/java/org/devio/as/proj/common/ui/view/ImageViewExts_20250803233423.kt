package org.devio.`as`.proj.common.ui.view

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.Drawable
import android.util.Log
import android.widget.ImageView
import androidx.databinding.BindingAdapter
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.bitmap_recycle.BitmapPool
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.target.SimpleTarget
import com.bumptech.glide.request.transition.Transition
import org.devio.hi.library.util.HiViewUtil
import java.net.URL

fun ImageView.loadUrl(url: String?) {
    Log.d("ImageViewExts", "loadUrl: url=$url")
    if (HiViewUtil.isActivityDestroyed(context)) return
    Glide.with(context).load(url).into(this)
}



/**
 * @description:
 * 用于拿到加载的图片的回调资源
 * @author: forchan
 * @date: 2025/7/23 22:52
 */
fun ImageView.loadUrl(url: String?, callback: (Drawable) -> Unit) {
    /**
     * @description: 如果 context 属于不可用 就会抛出异常: you cannot load url from url, because it will be blocked by CORS,所以需要检查一下context是否可用
     * @author: forchan
     * @date: 2025/7/23 14:23
     */
    if (HiViewUtil.isActivityDestroyed(context)) return
    /**
     * @description:
     * 使用 Glide 库加载指定 URL 的图片
     * context 是 ImageView 的上下文
     * url 是要加载的图片地址
     * @author: forchan
     * @date: 2025/7/23 22:49
     */
    Glide.with(context).load(url).into(object : SimpleTarget<Drawable>() {
        /**
         * @description:
         * 当图片加载完成并准备好时，Glide 会调用 onResourceReady 方法
         * resource: Drawable 就是加载完成的图片资源
         * transition 是过渡动画相关信息（可为空）
         * 调用传入的 callback(resource) 将图片资源传递给调用者
         * @author: forchan
         * @date: 2025/7/23 22:49
         */
        override fun onResourceReady(
            resource: Drawable,
            transition: Transition<in Drawable>?
        ) {
            callback(resource)
        }
    })
}


fun ImageView.loadCircle(url: String) {
    if (HiViewUtil.isActivityDestroyed(context)) return
    Glide.with(this).load(url)
        .transform(CircleCrop()).into(this)
}

//巨坑，glide 的 图片裁剪 和 imageview scaleType 有冲突。 centerCrop .
//这里使用date数据绑定的思想
@BindingAdapter("url")
fun ImageView.loadUrlBinding(url: String?) {
    Log.d("ImageViewExts", "loadUrlBinding: url=$url")
    loadUrl(url)
}

@BindingAdapter(value = ["url","corner"], requireAll = false)
fun ImageView.loadCorner(url: String?, corner: Int) {
    Log.d("ImageViewExts", "loadCorner: url=$url, corner=$corner")
    if (HiViewUtil.isActivityDestroyed(context)) return
    val transform = Glide.with(this).load(url).transform(CenterCrop())
    if (corner > 0) {
        transform.transform(RoundedCorners(corner))
    }
    transform.into(this)
}

fun ImageView.loadCircleBorder(
    url: String,
    borderWidth: Float = 0f,
    borderColor: Int = Color.WHITE
) {
    if (HiViewUtil.isActivityDestroyed(context)) return
    Glide.with(this).load(url).transform(CircleBorderTransform(borderWidth, borderColor)).into(this)

}

class CircleBorderTransform(private val borderWidth: Float, borderColor: Int) : CircleCrop() {
    private var borderPaint: Paint = Paint(Paint.ANTI_ALIAS_FLAG)

    init {
        borderPaint.color = borderColor
        borderPaint.style = Paint.Style.STROKE
        borderPaint.strokeWidth = borderWidth
    }

    override fun transform(
        pool: BitmapPool,
        toTransform: Bitmap,
        outWidth: Int,
        outHeight: Int
    ): Bitmap {
        val transform = super.transform(pool, toTransform, outWidth, outHeight)
        val canvas = Canvas(transform)

        val halfWidth = outWidth / 2.toFloat()
        val halfHeight = outHeight / 2.toFloat()
        canvas.drawCircle(
            halfWidth,
            halfHeight,
            halfWidth.coerceAtMost(halfHeight) - borderWidth / 2,
            borderPaint
        )
        canvas.setBitmap(null)
        return transform
    }
}