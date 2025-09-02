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
import org.devio.hi.library.util.HiRes
import org.devio.hi.ui.R
import org.devio.hi.ui.iconfont.IconFontButton
import org.devio.hi.ui.iconfont.IconFontTextView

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

    //副标题 - 【问题1: 变量命名不一致】原来是subTitleView，应该是subtitleView
    private var subtitleView: IconFontTextView? = null

    //父组件包裹主标题和副标题
    private var titleContainer: LinearLayout? = null

    init {
        // 【修复: 使用TextUtils.isEmpty而不是?.isNotEmpty()】
        if (!TextUtils.isEmpty(navAttrs.navTitle)) {
            //设置主标题
            setTitle(navAttrs.navTitle!!)
        }
        //设置副标题 - 添加安全检查
        if (!TextUtils.isEmpty(navAttrs.navSubtitle)) {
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
        // 【修复: 方法名拼写错误】原来是addLefView，应该是addLeftView
        addLeftView(button, generateTextButtonLayoutParams())
        return button
    }

    //防止标题的长度溢出
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        
        // 【修复: 添加空值检查】
        if (titleContainer != null) {
            var leftUseSpace = paddingLeft
            // 【修复: 去掉不必要的isNotEmpty检查】
            for (view in mLeftViewList) {
                leftUseSpace += view.measuredWidth
            }

            //计算右侧已占用的空间
            var rightUseSpace = paddingRight
            for (view in mRightViewList) {
                rightUseSpace += view.measuredWidth
            }

            //这里是他想要的宽度 500
            val titleContainerWidth = titleContainer!!.measuredWidth
            //减2倍的原因是为了让标题居中,左右空余距离一致
            // 【修复: 使用Math.max而不是max】
            val remainingSpace = measuredWidth - Math.max(leftUseSpace, rightUseSpace) * 2

            //如果剩余的空间小于想要的标题空间
            if (remainingSpace < titleContainerWidth) {
                val size = MeasureSpec.makeMeasureSpec(
                    remainingSpace,
                    MeasureSpec.EXACTLY
                )
                titleContainer!!.measure(size, heightMeasureSpec)
            }
        }
    }

    // 【修复: 改为public方法】
    fun addLeftView(
        view: View,
        params: LayoutParams
    ) {
        val viewId = view.id
        if (viewId == View.NO_ID) {
            // 【修复: 错误信息拼写】原来是"ab unique"，应该是"an unique"
            throw IllegalStateException("left view must has an unique id.")
        }
        if (mLeftLastViewId == View.NO_ID) {
            // 【可选: 使用简化常量】可以用ALIGN_PARENT_LEFT代替RelativeLayout.ALIGN_PARENT_LEFT
            params.addRule(RelativeLayout.ALIGN_PARENT_LEFT, viewId)
        } else {
            params.addRule(RelativeLayout.RIGHT_OF, mLeftLastViewId)
        }

        mLeftLastViewId = viewId
        params.alignWithParent = true   //alignParentIfMissing
        mLeftViewList.add(view)
        addView(view, params)
    }

    fun addRightTextButton(@StringRes stringRes: Int, viewId: Int): Button {
        // 【问题2: 严重错误 - 调用了错误的方法】原来调用addLeftTextButton，应该调用addRightTextButton
        return addRightTextButton(HiRes.getString(stringRes), viewId)
    }

    //重载
    fun addRightTextButton(buttonText: String, viewId: Int): Button {
        val button = generateTextButton()
        button.apply {
            this.text = buttonText
            this.id = viewId
            // 【修复: 去掉不必要的== true】
            if (mRightViewList.isEmpty()) {
                //说明我们之前没有添加过任何按钮
                this.setPadding(
                    navAttrs.horPadding,
                    0,
                    navAttrs.horPadding * 2,
                    0
                )
            } else {
                this.setPadding(navAttrs.horPadding, 0, navAttrs.horPadding, 0)
            }
        }
        addRightView(button, generateTextButtonLayoutParams())
        return button
    }

    // 【修复: 改为public方法】
    fun addRightView(
        view: View,
        params: LayoutParams
    ) {
        val viewId = view.id
        if (viewId == View.NO_ID) {
            throw IllegalStateException("right view must has an unique id.")
        }
        if (mRightLastViewId == View.NO_ID) {
            params.addRule(RelativeLayout.ALIGN_PARENT_RIGHT, viewId)
        } else {
            params.addRule(RelativeLayout.LEFT_OF, mRightLastViewId)
        }

        mRightLastViewId = viewId
        params.alignWithParent = true   //alignParentIfMissing
        mRightViewList.add(view)
        addView(view, params)
    }



    // 【修复: setCenterView方法的逻辑错误】
    fun setCenterView(view: View) {
        var params = view.layoutParams
        if (params == null) {
            params = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
        } else if (params !is LayoutParams) {
            //重新构建
            params = LayoutParams(params)
        }

        val centerViewParams = params as LayoutParams
        
        // 只有当左右两侧都有视图时，才添加相对位置规则
        if (mLeftLastViewId != View.NO_ID) {
            centerViewParams.addRule(RIGHT_OF, mLeftLastViewId)
        }
        if (mRightLastViewId != View.NO_ID) {
            centerViewParams.addRule(LEFT_OF, mRightLastViewId)
        }
        
        // 设置垂直居中
        centerViewParams.addRule(CENTER_VERTICAL)
        
        // 如果没有左右视图，则居中显示
        if (mLeftLastViewId == View.NO_ID && mRightLastViewId == View.NO_ID) {
            centerViewParams.addRule(CENTER_IN_PARENT)
        }
        
        addView(view, centerViewParams)
    }

    //设置主副标题对齐
    fun setTitle(title: String) {
        ensureTitleView()
        titleView?.text = title
        // 【修复: 使用TextUtils.isEmpty】
        titleView?.visibility = if (TextUtils.isEmpty(title)) GONE else VISIBLE
    }

    fun setSubtitle(subtitle: String) {
        // 【修复: 方法名改为ensureSubtitleView】
        ensureSubtitleView()
        updateTitleViewStyle()
        // 【修复: 变量名改为subtitleView】
        subtitleView?.text = subtitle
        subtitleView?.visibility = if (TextUtils.isEmpty(subtitle)) GONE else VISIBLE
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
            // 【修复: 使用TextUtils.isEmpty检查】
            if (subtitleView == null || TextUtils.isEmpty(subtitleView!!.text)) {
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

    // 【修复: 方法名改为ensureSubtitleView】
    private fun ensureSubtitleView() {
        if (subtitleView == null) {
            subtitleView = IconFontTextView(context, null)
            subtitleView?.apply {
                this.gravity = Gravity.CENTER //居中显示
                isSingleLine = true //单行显示
                ellipsize = TextUtils.TruncateAt.END
                setTextColor(navAttrs.subTitleTextColor)
                // 【修复: 去掉重复的textSize设置】只保留setTextSize
                setTextSize(TypedValue.COMPLEX_UNIT_PX, navAttrs.subTitleSize)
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
            // 【问题4: 文字大小单位错误】原来是SP，应该是PX
            this.setTextSize(TypedValue.COMPLEX_UNIT_PX, navAttrs.btnTextSize)
            this.setTextColor(navAttrs.btnTextColor)
            this.gravity = Gravity.CENTER
            // 【问题5: 缺少重要属性】添加includeFontPadding
            this.includeFontPadding = false
        }
        return button
    }
}
