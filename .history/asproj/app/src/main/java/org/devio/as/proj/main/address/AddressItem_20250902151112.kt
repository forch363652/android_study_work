package org.devio.`as`.proj.main.address

import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.FragmentManager
import org.devio.`as`.proj.main.order.Address
import org.devio.hi.ui.item.HiDataItem
import org.devio.hi.ui.item.HiViewHolder
import org.devio.`as`.proj.main.R
import org.devio.`as`.proj.main.databinding.ActivityAddressListItemBinding
import org.devio.`as`.proj.main.fragment.address.AddEditingDialogFragment
import org.devio.`as`.proj.main.viewmodel.AddressViewModel
import org.devio.hi.library.util.HiRes

/**
 * @description: 创建addressItem$
 * @author: $
 * @date: $ $
 */
class AddressItem(
    var address: Address,
    val fm: FragmentManager,
    val removeItemCallback: (Address, AddressItem) -> Unit,
    val itemClickCallback: (Address) -> Unit,
    val viewModel: AddressViewModel
) : HiDataItem<Address, HiViewHolder>() {
    private lateinit var bindingItem: ActivityAddressListItemBinding
    //记录一下选中状态
    override fun onBindData(holder: HiViewHolder, position: Int) {
        val context = holder.itemView.context
        bindingItem = ActivityAddressListItemBinding.bind(holder.itemView)
        bindingItem.userName.text = address.receiver
        bindingItem.userPhone.text = address.phoneNum
        bindingItem.userAddress.text =
            "${address.province} ${address.city} ${address.area} ${address.detail}"
        bindingItem.editAddress.setOnClickListener {
            val dialog = AddEditingDialogFragment.newInstance(address)
            dialog.setSavedAddressListener(object :
                AddEditingDialogFragment.onSavedAddressListener {
                override fun onSavedAddress(newAddress: Address) {
                    address = newAddress
                    refreshItem()
                }
            })
            dialog.show(fm, "edit_address")
        }
        //删除按钮的点击事件
        bindingItem.delete.setOnClickListener {
            AlertDialog.Builder(context)
                .setMessage(HiRes.getString(R.string.addreess_delete_title))
                .setNegativeButton(R.string.addreess_delete_cacel) { dialog, which ->
                    dialog.dismiss()
                }
                .setPositiveButton(R.string.addreess_delete_ensure) { dialog, which ->
                    dialog.dismiss()
                    removeItemCallback(address, this)
                }
                .setCancelable(false) // 防止点击外部区域关闭对话框
                .show()
        }
        holder.itemView.setOnClickListener {
            itemClickCallback(address)
        }
        bindingItem.defaultAddress.setOnClickListener {
            viewModel.checkedPosition = position
            //点击地址选中器的时候要刷新一下状态
            viewModel.checkedAddressItem?.refreshItem()
            viewModel.checkedAddressItem = this
            refreshItem()
        }

        //标记一下当前位置是不是选择块
        val select = viewModel.checkedAddressItem == this && viewModel.checkedPosition ==position
        bindingItem.defaultAddress.setTextColor(HiRes.getColor(if (select) R.color.color_dd2 else R.color.color_999))
        bindingItem.defaultAddress.text =
            HiRes.getString(if (select) R.string.address_default else R.string.set_default_address)
        bindingItem.defaultAddress.setCompoundDrawablesWithIntrinsicBounds(
            if (select)R.drawable.ic_checked_red else 0,
            0,
            0,
            0
        )
    }

    override fun getItemLayoutRes(): Int {
        return R.layout.activity_address_list_item
    }

}