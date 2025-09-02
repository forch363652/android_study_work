package org.devio.`as`.proj.main.address

import android.app.ActionBar.LayoutParams
import android.content.Context
import android.graphics.Color
import android.view.ViewGroup
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.qualifiers.ActivityContext
import dagger.hilt.android.scopes.ActivityScoped
import org.devio.`as`.proj.common.ui.view.EmptyView
import org.devio.hi.library.util.HiRes
import org.devio.`as`.proj.main.R
/**
 * @description: $
 * @author: $
 * @date: $ $
 */

@Module
@InstallIn(ActivityComponent::class)
object AddressModule {


    @Provides
    @ActivityScoped //表明是单例
    fun newEmptyView(@ActivityContext context: Context): EmptyView {
        val emptyView = EmptyView(context)
        emptyView.setBackgroundColor(Color.WHITE)
        emptyView.layoutParams =
            ViewGroup.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
        emptyView.setIcon(R.string.list_empty)
        emptyView.setDesc(HiRes.getString(R.string.list_empty_desc))
        return emptyView
    }
}