package org.devio.`as`.proj.main.address

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Route
import org.devio.`as`.proj.common.ui.component.HiBaseActivity
import org.devio.`as`.proj.common.ui.view.EmptyView
import org.devio.`as`.proj.main.databinding.ActivityAddressListBinding
import org.devio.`as`.proj.main.route.RouteFlag
import org.devio.`as`.proj.main.viewmodel.AddressViewModel
import org.devio.hi.library.util.HiStatusBar
import org.devio.`as`.proj.main.R
import org.devio.`as`.proj.main.fragment.address.AddEditingDialogFragment
import org.devio.`as`.proj.main.fragment.address.AddEditingDialogFragment.Companion.KEY_ADDRESS_PARAMS
import org.devio.`as`.proj.main.fragment.address.AddEditingDialogFragment.onSavedAddressListener
import org.devio.`as`.proj.main.order.Address
import org.devio.hi.ui.item.HiAdapter

/**
 * @description: 创建地址编辑栏$
 * @author: $
 * @date: $ $
 */
@Route(path = "/address/list", extras = RouteFlag.FLAG_LOGIN)
class AddressListActivity : HiBaseActivity() {
    private var _binding: ActivityAddressListBinding? = null
    private val binding get() = _binding!!

    private lateinit var emptyView: EmptyView
    private val viewModel: AddressViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityAddressListBinding.inflate(layoutInflater)

        //设置白底黑字
        HiStatusBar.setStatusBar(this, true, translucent = false)
        setContentView(_binding?.root)
        
        // 初始化 EmptyView
        initEmptyView()
        
        initView()
        viewModel.queryAddress().observe(this, Observer {
            if (!it.isNullOrEmpty()) {
                bindData(it)
            } else {
                showHideEmptyView(true)
            }
        })
    }

    private fun initEmptyView() {
        emptyView = EmptyView(this)
        emptyView.setBackgroundColor(android.graphics.Color.WHITE)
        emptyView.layoutParams = android.view.ViewGroup.LayoutParams(
            android.app.ActionBar.LayoutParams.MATCH_PARENT, 
            android.app.ActionBar.LayoutParams.MATCH_PARENT
        )
        emptyView.setIcon(R.string.list_empty)
        emptyView.setDesc(org.devio.hi.library.util.HiRes.getString(R.string.list_empty_desc))
    }

    private fun bindData(addressList: List<Address>) {
        val items = arrayListOf<AddressItem>()
        for (address in addressList){
            items.add(newAddressItem(address))
        }
        val hiAdapter: HiAdapter = binding.recyclerView.adapter as HiAdapter
        hiAdapter.clearItems()
        hiAdapter.addItems(items,true)


    }

    private fun newAddressItem(address: Address): AddressItem {

        return AddressItem(address,supportFragmentManager,itemClickCallback={
            it->
            val intent = Intent()
            intent.putExtra("result",it)
            setResult(Activity.RESULT_OK,intent)
            finish()
        },removeItemCallback = { it, addressItem ->
            viewModel.deleteAddress( address.id).observe(this, Observer{
                success->
                if (success){
                    addressItem.removeItem()

                }
            })
        }, viewModel = viewModel)
    }

    private val adapterDataObserver = object : RecyclerView.AdapterDataObserver() {

        //新增地址的时候
        override fun onItemRangeInserted(positionStart: Int, itemCount: Int) {
            showHideEmptyView(false)
        }


        //代表地址的删减
        override fun onItemRangeRemoved(positionStart: Int, itemCount: Int) {
            binding.recyclerView.post {
                if (binding.recyclerView.adapter!!.itemCount <= 0) {
                    showHideEmptyView(true)
                }
            }
        }

    }

    private fun initView() {
        //设置左侧导航栏点击按钮事件
        binding.navBar.setNavListener(View.OnClickListener {
            onBackPressed()
        })
        //右侧按钮用于新增地址
        binding.navBar.addRightTextButton(R.string.nav_add_address, R.id.nav_id_add_address)
            .setOnClickListener {
                //拉起地址编辑器和对话框
                showAddEditingDialog()
            }
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = HiAdapter(this)
        //注册一个观察者，观察数据的变化
        binding.recyclerView.adapter?.registerAdapterDataObserver(adapterDataObserver)


    }


    private fun showAddEditingDialog() {
        val addEditingDialog = AddEditingDialogFragment.newInstance(null)
        addEditingDialog.setSavedAddressListener(object :
            onSavedAddressListener {
            override fun onSavedAddress(address: Address) {
                val hiAdapter: HiAdapter? = binding.recyclerView.adapter as HiAdapter?
                hiAdapter?.addItemAt(0, newAddressItem(address), true)
            }
        })
        addEditingDialog.show(supportFragmentManager, "add_address")
    }

    private fun showHideEmptyView(showEmpty: Boolean) {
        binding.recyclerView.isVisible = !showEmpty
        emptyView.isVisible = showEmpty
        if (emptyView.parent == null && showEmpty) {
            binding.rootLayout.addView(emptyView)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        binding.recyclerView.adapter?.unregisterAdapterDataObserver(adapterDataObserver)
        _binding = null


    }

}

