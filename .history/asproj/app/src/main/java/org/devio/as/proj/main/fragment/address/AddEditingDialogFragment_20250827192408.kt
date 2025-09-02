package org.devio.`as`.proj.main.fragment.address

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatDialogFragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import org.devio.`as`.proj.main.databinding.DialogAddNewAddressBinding
import org.devio.`as`.proj.main.order.Address
import org.devio.`as`.proj.main.R
import org.devio.`as`.proj.main.city.CItyMgr
import org.devio.`as`.proj.main.decorator.CitySelectorDialogFragment
import org.devio.`as`.proj.main.viewmodel.AddressViewModel
import org.devio.hi.ui.cityselector.Province

/**
 * @description: 创建添加下单地址详情界面$
 * @author: $
 * @date: $ $
 */
class AddEditingDialogFragment : AppCompatDialogFragment() {
    //获取viewModel
    private val viewModel by viewModels<AddressViewModel>()
    private var saveAddressListener: onSavedAddressListener? = null
    private var _binding: DialogAddNewAddressBinding? = null
    private val binding get() = _binding!!

    //对现有的地址进行编辑
    private var address: Address? = null
    private var selectProvince: Province? = null

    companion object {
        const val KEY_ADDRESS_PARAMS = "key_address"
        fun newInstance(address: Address?): AddEditingDialogFragment {
            val args = Bundle()
            //存储地址参数
            args.putParcelable(KEY_ADDRESS_PARAMS, address)
            val fragment = AddEditingDialogFragment()
            fragment.arguments = args
            return fragment
        }
    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = DialogAddNewAddressBinding.inflate(inflater, container, false)
        val window = dialog?.window
        //使用android.R.id.content作为dialog的父布局，在inflate布局的时候
        //会使用它的layoutParams来设置子view的宽高

        //这行代码将对话框窗口的背景设置为透明颜色
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        //右侧关闭按钮
        val closeBtn = binding.navBar.addRightTextButton(R.string.if_close, R.id.nav_id_close)
        closeBtn.textSize = 25f
        closeBtn.setOnClickListener { dismiss() }
        //设置右侧图标||选择城市区域
        binding.addressPick.getEditText()
            .setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_right_arrow, 0)
//        binding.addressPick.getEditText().keyListener = null    //不然键盘有输入
        //不能用isenable为false，不然不仅拉不起小键盘而且还会无法响应点击事件
        //不绘制焦点
        binding.addressPick.getEditText().isFocusable = false
        //点击之后也不获取焦点
        binding.addressPick.getEditText().isFocusableInTouchMode = false
        //添加点击事件
        binding.addressPick.getEditText().setOnClickListener {
            val liveData = CItyMgr.getCityData()
            liveData.removeObservers(viewLifecycleOwner)
            liveData.observe(viewLifecycleOwner, Observer {
                //拉起城市选择器
                if (it != null) {
                    val citySelector = CitySelectorDialogFragment.newInstance(selectProvince, it)
                    citySelector.setCitySelectListener(object :
                        CitySelectorDialogFragment.onCitySelectListener {
                        override fun onCitySelect(province: Province) {
                            updateAddressPick(province)
                        }
                    })
                    citySelector.show(childFragmentManager,"city_selector")
                } else {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.please_select_a_city), Toast.LENGTH_SHORT
                    ).show()
                }
            }
            )
        }
        //调整详细位置的显示位置||详细地址
        binding.addressDetail.getTitleView().gravity = Gravity.TOP
        binding.addressDetail.getEditText().gravity = Gravity.TOP
        binding.addressDetail.getEditText().isSingleLine = false

        //如果详细地址不为空，我们就要把数据回填上去,数据回填
        if (address != null) {
            binding.userName.getEditText().setText(address!!.receiver)
            binding.userPhone.getEditText().setText(address!!.phoneNum)
            binding.addressPick.getEditText()
                .setText("${address!!.province} ${address!!.city} ${address!!.area}")
            binding.addressDetail.getEditText().setText(address!!.detail)
        }
        binding.actionSaveAddress.setOnClickListener {
            //保存地址
            saveAddress()
        }


    }

    private fun updateAddressPick(province: Province) {
        this.selectProvince = province
        binding.addressPick.getTitleView().text =
            "${province.districtName} ${province.selectCity?.districtName}  ${province.selectDistrict?.districtName}"
    }

    private fun saveAddress() {
        //拿到输入的手机号或者用户名
        val phoneNum = binding.userPhone.getEditText().text.toString().trim()
        val receiver = binding.userName.getEditText().text.toString().trim()
        val addressDetail = binding.addressDetail.getEditText().text.toString().trim()
        val cityArea = binding.addressPick.getEditText().text.toString().trim()
        if (phoneNum.isEmpty() || receiver.isEmpty() || addressDetail.isEmpty() || cityArea.isEmpty() || selectProvince == null || selectProvince?.selectCity == null || selectProvince?.selectDistrict == null) {
            Toast.makeText(
                context,
                getString(R.string.address_info_too_simple), Toast.LENGTH_SHORT
            ).show()
            return
        }
        val province = selectProvince?.districtName ?: address?.province
        val city = selectProvince?.selectCity?.districtName ?: address?.city
        val district = selectProvince?.selectDistrict?.districtName ?: address?.area
        if (address == null) {
            //新增地址保存 todo:等城市选择器有了再保存
            viewModel.saveAddress(
                province!!,
                city!!,
                district!!,
                detail = addressDetail,
                recevier = receiver,
                phoneNum = phoneNum
            ).observe(viewLifecycleOwner, observer)

        } else {
            //更新地址
            viewModel.updateAddress(
                address!!.id,
                province!!,
                city!!,
                area = district!!,
                detail = addressDetail,
                recevier = receiver,
                phoneNum = phoneNum
            ).observe(viewLifecycleOwner, observer)
        }
    }

    private val observer = Observer<Address?> {
        if (it != null) {
            saveAddressListener?.onSavedAddress(it)
            dismiss()
        }
    }

    fun setSavedAddressListener(listener: onSavedAddressListener) {
        this.saveAddressListener = listener
    }

    interface onSavedAddressListener {
        fun onSavedAddress(address: Address)
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //获取地址参数
        address = arguments?.getParcelable<Address>(KEY_ADDRESS_PARAMS)
    }


    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }


}

