package org.devio.hi.ui.title

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.os.Build
import android.text.TextUtils
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RelativeLayout
import androidx.annotation.RequiresApi
import androidx.annotation.StringRes
import androidx.core.view.isNotEmpty
import org.devio.hi.library.util.HiDisplayUtil
import org.devio.hi.library.util.HiRes
import org.devio.hi.ui.R
import org.devio.hi.ui.iconfont.IconFontButton
import org.devio.hi.ui.iconfont.IconFontTextView
import kotlin.math.max

/**
 * @description: 创建
 * @author: $
 * @date: $ $
 */

@RequiresApi(Build.VERSION_CODES.M)
class HiNavigationBar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : RelativeLayout(context, attrs, defStyleAttr) {
    //属性解析获取得控件内容
    private var navAttrs: Attrs? = null

    //创建集合存储左右按钮的个数
    private val mLeftViewList = ArrayList<View>()
    private val mRightViewList = ArrayList<View>()
    private var mLeftLastViewId = View.NO_ID
    private var mRightLastViewId = View.NO_ID

    //主标题
    private var titleView: IconFontTextView? = null

    //副标题
    private var subTitleView: IconFontTextView? = null

    //父组件包裹主标题和副标题
    private var titleContainer: LinearLayout? = null

    init {
        navAttrs = parseNavAttrs(context, attrs, defStyleAttr)
        if (navAttrs?.navTitle?.isNotEmpty() == true) {
            //设置主标题
            setTitle(navAttrs?.navTitle!!)
            //设置副标题
            setSubtitle(navAttrs?.navSubtitle!!)
        }
    }


    fun setNavListener(listener: OnClickListener) {
        if (navAttrs?.navIconStr!!.isNotEmpty() == true) {
            val navBackView = addLeftTextButton(navAttrs?.navIconStr!!, R.integer.id_left_back_view)
            navBackView.setOnClickListener(listener)


        }
    }

    //添加往左侧添加按钮的能力
    fun addLeftTextButton(@StringRes stringRes: Int, viewId: Int): Button {
        return addLeftTextButton(HiRes.getString(stringRes), viewId)
    }

    //重载
    fun addLeftTextButton(buttonText: String, viewId: Int): Button {
        val button = generateTextButton()
        button.apply {
            this.text = buttonText
            this.id = viewId
            if (mLeftViewList.isEmpty()) {
                //说明我们之前没有添加过任何按钮
                this.setPadding(
                    navAttrs?.horPadding?.times(2) ?: 16,
                    0,
                    navAttrs?.horPadding ?: 16,
                    0
                )
            } else {
                this.setPadding(navAttrs?.horPadding ?: 16, 0, navAttrs?.horPadding ?: 16, 0)
            }
        }
        addLefView(button, generateTextButtonLayoutParams())
        return button
    }

    //防止标题的长度溢出
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        var leftUseSpace = paddingLeft
        if (titleContainer?.isNotEmpty() == true) {
            //计算左侧占用了多少的空间

            for (view in mLeftViewList) {
                leftUseSpace += view.measuredWidth
            }
        }


        //计算右侧已占用的空间
        var rightUseSpace = paddingRight
        if (titleContainer?.isNotEmpty() == true) {
            //计算右侧占用了多少的空间
            for (view in mRightViewList) {
                rightUseSpace += view.measuredWidth
            }
        }


        //这里是他想要的宽度 500
        val titleContainerWidth = titleContainer!!.measuredWidth
        //减2倍的原因是为了让标题居中,左右空余距离一致
        val remainingSpace = measuredWidth - max(leftUseSpace, rightUseSpace).times(2)

        //如果剩余的空间小于想要的标题空间
        if (remainingSpace < titleContainerWidth) {
            val size = MeasureSpec.makeMeasureSpec(
                remainingSpace,
                MeasureSpec.EXACTLY
            )
            titleContainer!!.measure(size, heightMeasureSpec)

        }
    }


    private fun addLefView(
        view: View,
        params: LayoutParams
    ) {
        val viewId = view.id
        if (viewId == View.NO_ID) {
            throw IllegalStateException("left view must has ab unique id")
        }
        if (mLeftLastViewId == View.NO_ID) {
            params.addRule(RelativeLayout.ALIGN_PARENT_LEFT, viewId)
        } else {
            params.addRule(RelativeLayout.RIGHT_OF, mLeftLastViewId)
        }

        mLeftLastViewId = viewId
        params.alignWithParent = true   //aiginParentIf Missing
        mLeftViewList.add(view)
        addView(view, params)
    }


    fun addRightTextButton(@StringRes stringRes: Int, viewId: Int): Button {
        return addLeftTextButton(HiRes.getString(stringRes), viewId)
    }

    //重载
    fun addRightTextButton(buttonText: String, viewId: Int): Button {
        val button = generateTextButton()
        button.apply {
            this.text = buttonText
            this.id = viewId
            if (mRightViewList.isEmpty()) {
                //说明我们之前没有添加过任何按钮
                this.setPadding(
                    navAttrs?.horPadding?.times(1) ?: 16,
                    0,
                    navAttrs?.horPadding?.times(2) ?: 16,
                    0
                )
            } else {
                this.setPadding(navAttrs?.horPadding ?: 16, 0, navAttrs?.horPadding ?: 16, 0)
            }
        }
        addRightView(button, generateTextButtonLayoutParams())
        return button
    }

    private fun addRightView(
        view: View,
        params: LayoutParams
    ) {
        val viewId = view.id
        if (viewId == View.NO_ID) {
            throw IllegalStateException("right view must has ab unique id")
        }
        if (mRightLastViewId == View.NO_ID) {
            params.addRule(RelativeLayout.ALIGN_PARENT_RIGHT, viewId)
        } else {
            params.addRule(RelativeLayout.LEFT_OF, mRightLastViewId)
        }

        mRightLastViewId = viewId
        params.alignWithParent = true   //aiginParentIf Missing
        mRightViewList.add(view)
        addView(view, params)
    }

    //设置主副标题对齐
    fun setTitle(title: String) {
        ensureTitleView()
        titleView?.text = title
        titleView?.visibility = if (title.isEmpty() == true) GONE else VISIBLE
    }

    fun setSubtitle(subTitle: String) {
        ensureSubTitleView()
        updateTitleViewStyle()
        subTitleView?.text = subTitle
        subTitleView?.visibility = if (subTitle.isEmpty() == true) GONE else VISIBLE

    }


    private fun ensureTitleView() {
        if (titleView == null) {
            titleView = IconFontTextView(context, null)
            titleView?.apply {
                this.gravity = Gravity.CENTER //居中显示
                isSingleLine = true //单行显示
                ellipsize = TextUtils.TruncateAt.END
                setTextColor(navAttrs?.titleTextColor ?: 16)
                updateTitleViewStyle()
                ensureTitleContainer()
                //添加到第一个位置上面去
                titleContainer?.addView(this, 0)
            }
        }
    }

    //出现副标题的时候，主标题的字号会小一些
    fun updateTitleViewStyle() {
        if (titleView != null) {
            //当没有副标题的时候
            if (subTitleView == null || subTitleView?.text?.isEmpty() == true) {
                titleView?.setTextSize(TypedValue.COMPLEX_UNIT_PX, navAttrs!!.titleTextSize)
                //只有主标题显示，我们把字体设置为粗体
                titleView?.typeface = Typeface.DEFAULT_BOLD
            } else {
                titleView?.setTextSize(
                    TypedValue.COMPLEX_UNIT_PX,
                    navAttrs!!.titleTextSizeWithSubTitle
                )
                //设置为正常的字体大小
                titleView?.typeface = Typeface.DEFAULT
            }
        }
    }


    private fun ensureTitleContainer() {
        if (titleContainer == null) {
            titleContainer = LinearLayout(context)
            titleContainer?.apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                val params = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT)
                params.addRule(RelativeLayout.CENTER_IN_PARENT) //位于parent的中间位置
                this@HiNavigationBar.addView(this, params)
            }

        }


    }

    private fun ensureSubTitleView() {
        if (subTitleView == null) {
            subTitleView = IconFontTextView(context, null)
            subTitleView?.apply {
                this.gravity = Gravity.CENTER //居中显示
                isSingleLine = true //单行显示
                ellipsize = TextUtils.TruncateAt.END
                setTextColor(navAttrs!!.subTitleTextColor)
                setTextSize(navAttrs!!.subTitleSize)
                textSize = navAttrs!!.subTitleSize
                //添加到titleContainer
                ensureTitleContainer()
                titleContainer?.addView(this)
            }
        }
    }


    private fun generateTextButtonLayoutParams(): LayoutParams {
        return LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT)
    }


    private fun generateTextButton(): Button {
        val button = IconFontButton(context)
        button.apply {
            //去除默认背景
            this.setBackgroundResource(0)
            this.minWidth = 0
            this.minimumWidth = 0
            this.minHeight = 0
            this.minimumHeight = 0
            this.setTextSize(TypedValue.COMPLEX_UNIT_SP, navAttrs?.btnTextSize ?: 16f)
            this.setTextColor(navAttrs?.btnTextColor)
            this.gravity = Gravity.CENTER
        }
        return button
    }


    @RequiresApi(Build.VERSION_CODES.M)
    @SuppressLint("ResourceType")
    private fun parseNavAttrs(
        context: Context,
        attrs: AttributeSet?,
        defStyleAttr: Int
    ): Attrs {
        val value = TypedValue()

        //true的含义是指是否解析reference的资源
        context.theme.resolveAttribute(R.attr.navigationStyle, value, true)

        //解析的顺序是
        //xml-theme-navigationStyle --navigationStyle

        //解析结束
        val defStyleRes = if (value.resourceId!=0) value.resourceId else R.style.navigationStyle

        //使用obtainStyledAttributes 获取属性
        val array = context.obtainStyledAttributes(
            attrs,
            R.styleable.HiNavigationBar,
            defStyleAttr,
            defStyleRes
        )
        //解析左侧返回按钮的字符串
        val navIcon = array.getString(R.styleable.HiNavigationBar_nav_icon)
        //解析标题字符串
        val navTitle = array.getString(R.styleable.HiNavigationBar_nav_title)
        //副标题
        val navSubTitle = array.getString(R.styleable.HiNavigationBar_nav_subtitle)
        //水平间距
        val horPadding = array.getDimensionPixelSize(R.styleable.HiNavigationBar_hor_padding, 0)
        //解析每个按钮的TextSize
        val btnTextSize = array.getDimensionPixelSize(
            R.styleable.HiNavigationBar_text_btn_text_size,
            HiDisplayUtil.sp2px(16f)
        )


        //解析每个按钮的颜色
        val btnTextColor = array.getColorStateList(R.styleable.HiNavigationBar_text_btn_text_color)
        //解析标题的文字大小
        val titleTextSize = array.getDimensionPixelSize(
            R.styleable.HiNavigationBar_title_text_size,
            HiDisplayUtil.sp2px(17f)
        )

        //当副标题出现的时候，主标题的字号应该小一些
        val titleTextSizeWithSubTitle = array.getDimensionPixelSize(
            R.styleable.HiNavigationBar_title_text_size_with_subTitle,
            HiDisplayUtil.sp2px(16f)
        )
        //主标题的颜色
        val titleTextColor = array.getColor(
            R.styleable.HiNavigationBar_title_text_color,
            HiRes.getColor(R.color.hi_tabtop_normal_color)
        )
        //副标题的的大小
        val subTitleTextSize = array.getDimensionPixelSize(
            R.styleable.HiNavigationBar_subTitle_text_size,
            HiDisplayUtil.sp2px(14f)
        )
        //副标题的颜色
        val subTitleTextColor = array.getColor(
            R.styleable.HiNavigationBar_subTitle_text_color,
            HiRes.getColor(R.color.hi_tabtop_normal_color)
        )
        array.recycle()
        return Attrs(
            navIcon,
            navTitle,
            navSubTitle,
            horPadding,
            btnTextSize.toFloat(),
            btnTextColor,
            titleTextSize.toFloat(),
            titleTextSizeWithSubTitle.toFloat(),
            titleTextColor,
            subTitleTextSize.toFloat(),
            subTitleTextColor
        )
    }

    //上面解析完成之后会包装成Attrs类
    private data class Attrs(
        val navIconStr: String?,
        val navTitle: String?,
        val navSubtitle: String?,
        val horPadding: Int,
        val btnTextSize: Float,
        val btnTextColor: ColorStateList?,
        val titleTextSize: Float,
        val titleTextSizeWithSubTitle: Float,
        val titleTextColor: Int,
        val subTitleSize: Float,
        val subTitleTextColor: Int

    )


}