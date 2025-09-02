package org.devio.`as`.proj.main.order

import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.view.View.GONE
import androidx.activity.viewModels
import androidx.lifecycle.Observer
import androidx.core.content.ContextCompat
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
class OrderActivity : HiBaseActivity() {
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

        // 动态设置支付方式的 drawable
        setupPaymentDrawables()

        //微信支付
        binding.channelWxPay.setOnClickListener(channelPayListener)

        //支付宝支付
        binding.channelAliPay.setOnClickListener(channelPayListener)

        //立即购买
        binding.orderNow.setOnClickListener {
            showToast("no support for now")
        }

        // 初始化地址UI可见性 - 在数据加载前先显示添加地址按钮
        binding.addAddress.visibility = View.VISIBLE
        binding.mainAddress.visibility = View.GONE
        println("initView: 初始化地址UI可见性完成")
    }

    // 新增方法：动态设置支付方式的 drawable
    private fun setupPaymentDrawables() {
        // 创建选中状态的 drawable
        val checkedDrawable = ContextCompat.getDrawable(this, R.drawable.ic_checked_black)
        
        // 创建未选中状态的 drawable（透明占位符）
        val uncheckedDrawable = ContextCompat.getDrawable(this, R.drawable.shape_payway_placeholder)
        
        // 设置微信支付的 drawable
        binding.channelWxPay.setCompoundDrawablesWithIntrinsicBounds(
            null, null, uncheckedDrawable, null
        )
        
        // 设置支付宝支付的 drawable（默认选中）
        binding.channelAliPay.setCompoundDrawablesWithIntrinsicBounds(
            null, null, checkedDrawable, null
        )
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
        
        // 动态更新 drawable
        updatePaymentDrawables(aliPayChecked)
    }

    // 新增方法：更新支付方式的 drawable
    private fun updatePaymentDrawables(aliPayChecked: Boolean) {
        val checkedDrawable = ContextCompat.getDrawable(this, R.drawable.ic_checked_black)
        val uncheckedDrawable = ContextCompat.getDrawable(this, R.drawable.shape_payway_placeholder)
        
        if (aliPayChecked) {
            // 支付宝选中
            binding.channelAliPay.setCompoundDrawablesWithIntrinsicBounds(
                null, null, checkedDrawable, null
            )
            binding.channelWxPay.setCompoundDrawablesWithIntrinsicBounds(
                null, null, uncheckedDrawable, null
            )
        } else {
            // 微信选中
            binding.channelWxPay.setCompoundDrawablesWithIntrinsicBounds(
                null, null, checkedDrawable, null
            )
            binding.channelAliPay.setCompoundDrawablesWithIntrinsicBounds(
                null, null, uncheckedDrawable, null
            )
        }
    }

    private fun updateAddress(address: Address?) {
        // 添加调试日志
        println("updateAddress called, address: $address")
        
        //receiver用户名不能为空
        val hasMainAddress = address != null && !TextUtils.isEmpty(address.receiver)
        println("hasMainAddress: $hasMainAddress")
        
        // 设置可见性
        if (hasMainAddress) {
            // 有收货地址：隐藏添加地址按钮，显示收货地址信息
            binding.addAddress.visibility = View.GONE
            binding.mainAddress.visibility = View.VISIBLE
            println("显示收货地址信息，隐藏添加地址按钮")
            
            //绑定数据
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
            // 没有收货地址：显示添加地址按钮，隐藏收货地址信息
            binding.addAddress.visibility = View.VISIBLE
            binding.mainAddress.visibility = View.GONE
            println("显示添加地址按钮，隐藏收货地址信息")
            
            binding.addAddress.setOnClickListener {
                //弹窗 新增地址
                showToast("add new address")
            }
        }
        
        // 打印最终可见性状态
        println("addAddress visibility: ${binding.addAddress.visibility}")
        println("mainAddress visibility: ${binding.mainAddress.visibility}")
    }


}




