package org.devio.hi.ui.title

import android.content.Context
import android.graphics.Typeface
import android.text.TextUtils
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RelativeLayout
import androidx.annotation.StringRes
import androidx.core.view.isNotEmpty
import org.devio.hi.library.util.HiRes
import org.devio.hi.ui.R
import org.devio.hi.ui.iconfont.IconFontButton
import org.devio.hi.ui.iconfont.IconFontTextView
import org.devio.hi.ui.title.AttrsParse.Attrs
import org.devio.hi.ui.title.AttrsParse.parseNavAttrs
import kotlin.math.max

/**
 * @description: 创建
 * @author: $
 * @date: $ $
 */

class HiNavigationBar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : RelativeLayout(context, attrs, defStyleAttr) {
    //属性解析获得对象
    private var navAttrs: AttrsParse.Attrs = AttrsParse.parseNavAttrs(context, attrs, defStyleAttr)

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
        if (navAttrs.navTitle?.isNotEmpty() == true) {
            //设置主标题
            setTitle(navAttrs.navTitle!!)
        }
        //设置副标题 - 添加安全检查
        if (navAttrs.navSubtitle?.isNotEmpty() == true) {
            setSubtitle(navAttrs.navSubtitle!!)
        }

        if (navAttrs.lineHeight > 0) {
            addLineView()
        }

    }

    private fun addLineView() {
        val view = View(context)
        val params = LayoutParams(LayoutParams.MATCH_PARENT, navAttrs.lineHeight)
        params.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM)
        view.layoutParams = params
        view.setBackgroundColor(navAttrs.lineColor)
        addView(view)
    }
    fun setNavListener(listener: OnClickListener) {
        if (!TextUtils.isEmpty(navAttrs.navIconStr)) {
            val navBackView =
                addLeftTextButton(navAttrs.navIconStr!!, R.id.id_nav_left_back_view)
            navBackView.setTextSize(TypedValue.COMPLEX_UNIT_PX, navAttrs.navIconSize)
            navBackView.setTextColor(navAttrs.navIconColor)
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
        button.text = buttonText
        button.id = viewId
        if (mLeftViewList.isEmpty()) {
            button.setPadding(navAttrs.horPadding * 2, 0, navAttrs.horPadding, 0)
        } else {
            button.setPadding(navAttrs.horPadding, 0, navAttrs.horPadding, 0)
        }
        addLeftView(button, generateTextButtonLayoutParams())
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


    fun addRightTextButton(@StringRes stringRes: Int, viewId: Int): Button {
        return addRightTextButton(HiRes.getString(stringRes), viewId)
    }

    //重载
    fun addRightTextButton(buttonText: String, viewId: Int): Button {
        val button = generateTextButton()
        button.apply {
            this.text = buttonText
            this.id = viewId
            if (mRightViewList.isEmpty() == true) {
                //说明我们之前没有添加过任何按钮
                this.setPadding(
                    navAttrs.horPadding.times(1),
                    0,
                    navAttrs.horPadding.times(2),
                    0
                )
            } else {
                this.setPadding(navAttrs.horPadding, 0, navAttrs.horPadding, 0)
            }
        }
        addRightView(button, generateTextButtonLayoutParams())
        return button
    }

    fun addLeftView(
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

    fun addRightView(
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

    fun setCenterView(view: View) {
        var params = view.layoutParams
        if (params == null) {
            params = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
        } else if (params !is LayoutParams) {
            params = LayoutParams(params)
        }

        val centerViewParams = params as LayoutParams
        centerViewParams.addRule(RelativeLayout.RIGHT_OF, mLeftLastViewId)
        centerViewParams.addRule(RelativeLayout.LEFT_OF, mRightLastViewId)
        params.addRule(RelativeLayout.CENTER_VERTICAL)
        addView(view, centerViewParams)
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
                setTextColor(navAttrs.titleTextColor)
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
                titleView?.setTextSize(TypedValue.COMPLEX_UNIT_PX, navAttrs.titleTextSize)
                //只有主标题显示，我们把字体设置为粗体
                titleView?.typeface = Typeface.DEFAULT_BOLD
            } else {
                titleView?.setTextSize(
                    TypedValue.COMPLEX_UNIT_PX,
                    navAttrs.titleTextSizeWithSubTitle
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
                setTextColor(navAttrs.subTitleTextColor)
                setTextSize(navAttrs.subTitleSize)
                textSize = navAttrs.subTitleSize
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
            this.setTextSize(TypedValue.COMPLEX_UNIT_PX, navAttrs.btnTextSize)
            this.setTextColor(navAttrs.btnTextColor)
            this.gravity = Gravity.CENTER
            this.includeFontPadding = false
        }
        return button
    }

}
