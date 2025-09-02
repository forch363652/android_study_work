package org.devio.`as`.proj.main.order

import org.devio.hi.library.restful.HiCall
import org.devio.hi.library.restful.annotation.DELETE
import org.devio.hi.library.restful.annotation.Filed
import org.devio.hi.library.restful.annotation.GET
import org.devio.hi.library.restful.annotation.POST
import org.devio.hi.library.restful.annotation.PUT
import org.devio.hi.library.restful.annotation.Path

/**
 * @description: 创建下单界面地址栏目的接口$
 * @author: $
 * @date: $ $
 */
interface AddressApi {

    //查看 地址
    @GET("address")
    fun queryAddress(
        @Filed("pageIndex") pageIndex: Int,
        @Filed("pageSize") pageSize: Int
    ): HiCall<AddressModel>

    /**
     * @description:
     * {
     *   "area": "西湖区",
     *   "city": "杭州",
     *   "detail": "小西湖123号",
     *   "phoneNum": 15888888888,
     *   "province": "浙江",
     *   "receiver": "张三"
     * }
     * @author: forchan
     * @date: 2025/8/24 16:08
     */

    //添加地址 formPost为false，是因为采用的是application/json的格式，不是表单提交
    @POST("address", formPost = false)
    fun addAddress(
        @Filed("province") province: String,
        @Filed("city") city: String,
        @Filed("area") area: String,
        @Filed("detail") detail: String,
        @Filed("phoneNum") phoneNum: String,
        @Filed("receiver") receiver: String
    ): HiCall<String>

    //更新地址
    @PUT("address/{id}", formPost = false)
    fun updateAddress(
        @Path("id") id: String,
        @Filed("province") province: String,
        @Filed("area") area: String,
        @Filed("detail") detail: String,
        @Filed("phoneNum") phoneNum: String,
        @Filed("receiver") receiver: String
    ): HiCall<String>

    //删除地址
    @POST("address/{id}/delete")
    fun deleteAddress(@Path("id") id: String): HiCall<String>


}