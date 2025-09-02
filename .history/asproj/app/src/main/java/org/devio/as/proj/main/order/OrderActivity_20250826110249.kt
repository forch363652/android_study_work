package org.devio.`as`.proj.main.order

import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.view.View.GONE
import androidx.activity.viewModels
import androidx.lifecycle.Observer
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import org.devio.`as`.proj.common.ui.component.HiBaseActivity
import org.devio.`as`.proj.common.ui.view.loadUrl
import org.devio.`as`.proj.main.databinding.ActivityOrderBinding
import org.devio.`as`.proj.main.route.HiRoute
import org.devio.hi.library.util.HiStatusBar
import org.devio.`as`.proj.main.R
import org.devio.hi.library.util.HiRes

@Route(path = "/order/main")
class chong : HiBaseActivity() {
     private var _binding: ActivityOrderBinding? = null
     private val binding get() = _binding!!
     val viewModel by viewModels<OrderViewModel>()

    @JvmField
    @Autowired
    var shopName: String? = null

    @JvmField
    @Autowired
    var shopLogo: String? = null

    @JvmField
    @Autowired
    var goodsId: String? = null

    @JvmField
    @Autowired
    var goodsName: String? = null

    @JvmField
    @Autowired
    var goodsImage: String? = null

    @JvmField
    @Autowired
    var goodsPrice: String? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityOrderBinding.inflate(layoutInflater)
        //状态栏透明度和颜色间距处理
        HiStatusBar.setStatusBar(this, true, translucent = false)
        setContentView(_binding?.root)
        HiRoute.inject(this)
        initView()

        viewModel.queryMainAddress().observe(this, Observer{
            //更新地址
            updateAddress(it)
        })
        updateTotalPayPrice(binding.amountView.getAmountvalue())

    }


    private fun initView() {
        binding.navBar.setNavListener(View.OnClickListener {})

        //店铺名称.logo 商品主图 单价 和 商品名称
        shopLogo?.apply {
            binding.shopLogo.loadUrl(this)
        }
        binding.shopTitle.text = shopName
        goodsImage?.apply {
            binding.goodsImage.loadUrl(this)
        }
        binding.goodsTitle.text = goodsName
        binding.goodsPrice.text = goodsPrice

        //计数器
        binding.amountView.setAmountValueChangedListener {
            //更该底部栏的金额数量
            updateTotalPayPrice(it)
        }

        //微信支付
        binding.channelWxPay.setOnClickListener(channelPayListener)

        //支付宝支付
        binding.channelAliPay.setOnClickListener(channelPayListener)

        //立即购买
        binding.orderNow.setOnClickListener {
            showToast("no support for now")
        }

    }

    private fun updateTotalPayPrice(amount: Int) {
        binding.totalPayPrice.text = String.format(
            HiRes.getString(
                R.string.free_transport,
                PriceUtil.calculate(goodsPrice, amount)
            )
        )
    }

    private val channelPayListener = View.OnClickListener {
        val aliPayChecked = it.id == binding.channelAliPay.id
        binding.channelAliPay.isChecked = aliPayChecked
        binding.channelWxPay.isChecked = !aliPayChecked
    }

    private fun updateAddress(address: Address?) {
        //receiver用户名不能为空
        val hasMainAddress = address != null && !TextUtils.isEmpty(address.receiver)
        binding.addAddress.visibility = if (hasMainAddress) GONE else View.VISIBLE
        binding.mainAddress.visibility = if (hasMainAddress) View.VISIBLE else View.GONE
        //绑定数据
        if (hasMainAddress) {
            binding.userName.text = address!!.receiver
            binding.userPhone.text = address!!.phoneNum
            //拼接收货地址的省市区
            binding.userAddress.text = "${address!!.province} ${address!!.city} ${address.area}"
            //设置点击事件，跳转配制列表页面
            binding.mainAddress.setOnClickListener {
                //地址列表页
                showToast("address list")
            }
        } else {
            binding.addAddress.setOnClickListener {
                //弹窗 新增地址
                showToast("add new address")

            }
        }
    }


}




