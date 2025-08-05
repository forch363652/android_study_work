package org.devio.`as`.proj.main.fragment.detail

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.GridLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import org.devio.`as`.proj.common.ui.component.HiBaseActivity
import org.devio.`as`.proj.common.ui.view.EmptyView
import org.devio.`as`.proj.main.model.GoodsModel
import org.devio.`as`.proj.main.route.HiRoute
import org.devio.hi.library.util.HiStatusBar
import org.devio.`as`.proj.main.R
import org.devio.`as`.proj.main.biz.account.AccountManager
import org.devio.`as`.proj.main.biz.detail.CommentItem
import org.devio.`as`.proj.main.biz.detail.GalleryItem
import org.devio.`as`.proj.main.biz.detail.GoodsAttrItem
import org.devio.`as`.proj.main.biz.detail.ShopItem
import org.devio.`as`.proj.main.biz.detail.SimilarTitleItem
import org.devio.`as`.proj.main.biz.detail.TitleScorlListener
import org.devio.`as`.proj.main.databinding.ActivityDetailBinding
import org.devio.`as`.proj.main.fragment.home.GoodsItem
import org.devio.`as`.proj.main.model.DetailModel
import org.devio.`as`.proj.main.model.selectPrice
import org.devio.hi.library.log.HiLog
import org.devio.hi.ui.item.HiAdapter
import org.devio.hi.ui.item.HiDataItem
import kotlin.math.min

/**
 * @description: 商品详情页
 * @author:
 * @date
 */

@Route(path = "/detail/main")
class DetailActivity : HiBaseActivity() {

    companion object {
        private const val FAVORITESUCCESS = "收藏成功"
        private const val CANCELFAVORITESUCCESS = "取消收藏成功"
    }

    private lateinit var viewModel: DetailViewModel
    private var emptyView: EmptyView? = null
    private var _binding: ActivityDetailBinding? = null
    private val bingding get() = _binding!!

    /**
     * @description: 进入这个页面的时候，至少获得了网络id，这样拿到我们的请求
     * @author: forchan
     * @date: 2025/7/7 15:15
     */
    @JvmField
    @Autowired
    var goodsId: String? = null

    @JvmField
    @Autowired
    var goodsModel: GoodsModel? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        HiStatusBar.setStatusBar(this, true, statusBarColor = Color.TRANSPARENT, translucent = true)
        if (goodsId.isNullOrEmpty()) {
            goodsId = intent.getStringExtra("goodsId")
        }
        require(!goodsId.isNullOrEmpty()) { "goodsId must not be null or empty" }
        _binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(_binding?.root)
        HiRoute.inject(this)
        initView()
        //在预渲染的时候判断是否绑定 数据
        preBindData()
        queryDetailData()
    }

    private fun queryDetailData() {
        viewModel = DetailViewModel.get(goodsId, this)
        viewModel.queryDetailData().observe(this, Observer {
            if (it == null) {
                showEmpty()
            } else {
                bindData(it)
            }
        })
    }

    private fun preBindData() {
        if (goodsModel == null) return
        val hiAdapter = bingding.recyclerView.adapter as HiAdapter
        hiAdapter.addItemAt(
            0, HeaderItem(
                goodsModel!!.sliderImages,
                selectPrice(goodsModel!!.groupPrice, goodsModel!!.marketPrice),
                goodsModel!!.completedNumText.toString(),
                goodsModel!!.goodsName.toString()
            ), false
        )

    }

    private fun initView() {
        bingding.actionBack.setOnClickListener { onBackPressed() }
        bingding.recyclerView.layoutManager = GridLayoutManager(this, 2)
        bingding.recyclerView.adapter = HiAdapter(this)
        bingding.recyclerView.addOnScrollListener(TitleScorlListener(100f) {
            bingding.titleBar.setBackgroundColor(it)
        })
    }

    /**
     * @description: 这个地方开始绑定数据绑定的数据有:评论item 店铺模块 商品描述 相似商品
     * @author: forchan
     * @date: 2025/7/23 10:56
     */
    private fun bindData(detailModel: DetailModel) {
        bingding.recyclerView.visibility = View.VISIBLE
        emptyView?.visibility = View.GONE
        val hiAdapter = bingding.recyclerView.adapter as HiAdapter
        val dataItems = mutableListOf<HiDataItem<*, *>>()
        //头部模块
        dataItems.add(
            HeaderItem(
                detailModel.sliderImages,
                selectPrice(detailModel.groupPrice, detailModel.marketPrice),
                detailModel.completedNumText,
                detailModel.goodsName
            )
        )
        //评论item
        dataItems.add(CommentItem(detailModel))
        //店铺模块
        dataItems.add(ShopItem(detailModel))
        //商品描述
        dataItems.add(GoodsAttrItem(detailModel))
        //图库
        detailModel.gallery?.forEach {
            dataItems.add(GalleryItem(it))
        }

        //相似商品
        detailModel?.similarGoods?.let {
            dataItems.add(SimilarTitleItem())
            it.forEach { goodsModel ->
                // 只添加有效goodsId的商品，避免点击时出现异常
                if (!goodsModel.goodsId.isNullOrEmpty()) {
                    dataItems.add(GoodsItem(goodsModel, false))
                }
            }
        }

        //相似商品
        hiAdapter.clearItems()
        hiAdapter.addItems(dataItems, true)
        updateFavoriteActionFace(detailModel.isFavorite)
        updateOrderActionFace(detailModel)
    }

    @SuppressLint("SetTextI18n")
    private fun updateOrderActionFace(model: DetailModel) {
        //主要是绑定商品的价格
        bingding.actionOrder.text = selectPrice(
            model.groupPrice,
            model.marketPrice
        ) + getString(R.string.detail_order_action)
        //点击事件现在先不写

    }

    private fun updateFavoriteActionFace(favorite: Boolean) {
        bingding.actionFavorite.setOnClickListener {
            toggleFavorite()
        }
        bingding.actionFavorite.setTextColor(
            ContextCompat.getColor(
                this,
                if (favorite) R.color.color_dd2 else R.color.color_999
            )
        )

    }


    private fun toggleFavorite() {
        if (!AccountManager.isLogin()) {
            AccountManager.login(this, Observer { loginSuccess ->
                if (loginSuccess) {
                    toggleFavorite()
                }
            })
        } else {
            bingding.actionFavorite.isClickable = false
            viewModel.toggleFavourite().observe(this, Observer { success ->
                if (success != null) {
                    //网络成功
                    updateFavoriteActionFace(success)
                    val message = if (success) {
                        FAVORITESUCCESS
                    } else {
                        CANCELFAVORITESUCCESS
                    }
                    showToast(message)
                } else {
                    //网络失败
                }
                bingding.actionFavorite.isClickable = true
            })
        }

    }


//    private fun toggleFavourite() {
//        //如果没有登陆
//        if (!AccountManager.isLogin()) {
//            AccountManager.login(this, Observer { loginSuccess ->
//                if (loginSuccess) {
//                    toggleFavourite()
//                }
//            })
//        } else {
//            //防止重复点击
//            bingding.actionFavorite.isClickable = false
//            viewModel.toggleFavourite().observe(this, Observer { success ->
//                if (success != null) {
//                    //网络成功
//                    updateFavoriteActionFace(success)
//                    val message = if (success) {
//                        FAVORITESUCCESS
//                    } else {
//                        CANCELFAVORITESUCCESS
//                    }
//                    showToast(message)
//                } else {
//                    //网络失败
//
//                }
//
//                bingding.actionFavorite.isClickable = true
//            })
//        }
//    }


    private fun showEmpty() {
        if (emptyView == null) {
            emptyView = EmptyView(this)
            emptyView!!.setIcon(R.string.if_empty3)
            emptyView!!.setDesc(getString(R.string.list_empty_desc))
            val params = ConstraintLayout.LayoutParams(
                ConstraintLayout.LayoutParams.MATCH_PARENT,
                ConstraintLayout.LayoutParams.MATCH_PARENT
            )
            emptyView!!.layoutParams = params
            emptyView!!.setBackgroundColor(Color.WHITE)
            emptyView!!.setButton(getString(R.string.list_empty_action), View.OnClickListener {
                /**
                 * @description: 调用viewModel.queryDetailData()去刷新页面
                 * @author: forchan
                 * @date: 2025/7/7 22:44
                 */
                viewModel.queryDetailData()
            })

            bingding.rootContainer.addView(emptyView!!)
        }
        bingding.recyclerView.visibility = View.GONE
        emptyView!!.visibility = View.VISIBLE
    }

}




