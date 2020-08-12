package com.mondeique.siiot.Activities.Mypage.Deal.Sale

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.mondeique.siiot.Activities.Mypage.Deal.DealRecyclerViewAdapter
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.DealItemItemDecoration
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.Util.Token
import com.mondeique.siiot.data.domain.DealItemClass
import com.mondeique.siiot.data.network.HttpCore
import retrofit2.Call
import retrofit2.Response

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Activities that contain this fragment must implement the
 * [SalePageOnProcessFragment.OnFragmentInteractionListener] interface
 * to handle interaction events.
 * Use the [SalePageOnProcessFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class SalePageOnProcessFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var sellerId: Int? = null
//    private var listener: OnFragmentInteractionListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            sellerId = it.getInt(ARG_PARAM1)
        }
    }

    private var itemList = arrayListOf<DealItemClass>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view =  inflater.inflate(R.layout.fragment_purchased_onprocess, container, false)
        val noContentView = view.findViewById<ConstraintLayout>(R.id.dealPurchasingNoContent)
        val recyclerView = view.findViewById<RecyclerView>(R.id.dealPurchasingRecyclerView)
        view.findViewById<TextView>(R.id.textView15).text = "판매중인 상품이 없어요"

        Token.token?.let {

            HttpCore.service.getSaledOnProcessItem(it).enqueue(object : retrofit2.Callback<ArrayList<DealItemClass>>{
                override fun onFailure(call: Call<ArrayList<DealItemClass>>, t: Throwable) {
                    t.printStackTrace()
                }

                override fun onResponse(
                    call: Call<ArrayList<DealItemClass>>,
                    response: Response<ArrayList<DealItemClass>>
                ) {
                    if(response.isSuccessful){
                        itemList = response.body()!!
                        if(itemList.size == 0){
                            recyclerView.visibility = View.GONE
                            noContentView.visibility = View.VISIBLE
                        }else{
                            recyclerView.visibility = View.VISIBLE
                            noContentView.visibility = View.GONE
                            val mAdapter =
                                DealRecyclerViewAdapter(
                                    itemList
                                )
                            mAdapter.setPurchasedClickEvent(object :
                                DealRecyclerViewAdapter.PurchasedClickEvent {
                                override fun puchasedClickEvent(position: Int) {
                                    SiiotUtils.openActivityForResult(context as Activity, DealSaleItemDetailActivity::class.java, 1997){
                                        putInt("tradeId", itemList[position].tradeId)
                                    }
                                }
                            })
                            recyclerView.apply {
                                adapter = mAdapter
                                layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
                                val density = context.resources.displayMetrics.density
                                addItemDecoration(DealItemItemDecoration(density))
                            }
                        }
                    }
                }
            })
        }

        return view
    }

    // TODO: Rename method, update argument and hook method into UI event
//    fun onButtonPressed(uri: Uri) {
//        listener?.onFragmentInteraction(uri)
//    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
//        if (context is OnFragmentInteractionListener) {
//            listener = context
//        } else {
//            throw RuntimeException(context.toString() + " must implement OnFragmentInteractionListener")
//        }
    }

    override fun onDetach() {
        super.onDetach()
//        listener = null
    }

    /**
     * This interface must be implemented by activities that contain this
     * fragment to allow an interaction in this fragment to be communicated
     * to the activity and potentially other fragments contained in that
     * activity.
     *
     *
     * See the Android Training lesson [Communicating with Other Fragments]
     * (http://developer.android.com/training/basics/fragments/communicating.html)
     * for more information.
     */
//    interface OnFragmentInteractionListener {
//        // TODO: Update argument type and name
//        fun onFragmentInteraction(uri: Uri)
//    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment SalePageOnProcessFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: Int) =
            SalePageOnProcessFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_PARAM1, param1)
                }
            }
    }
}
