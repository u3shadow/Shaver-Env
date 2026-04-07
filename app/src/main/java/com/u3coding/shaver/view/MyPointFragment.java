package com.u3coding.shaver.view;

import android.content.Context;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;


import com.u3coding.shaver.R;
import com.u3coding.shaver.db.point.MyPoint;
import com.u3coding.shaver.db.wifi.Wifi;
import com.u3coding.shaver.db.wifi.WifiRepository;

import java.util.ArrayList;
import java.util.List;

public class MyPointFragment extends Fragment {

    private static final String ARG_COLUMN_COUNT = "column-count";
    private int mColumnCount = 1;
    private OnListFragmentInteractionListener mListener;
    private MyWifiRecyclerViewAdapter adapter;
    private View emptyView;
    private RecyclerView recyclerView;

   public MyPointFragment() {
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getArguments() != null) {
            mColumnCount = getArguments().getInt(ARG_COLUMN_COUNT);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
       List<Wifi> wifis = WifiRepository.getInstance(getActivity().getApplication()).getAllWifis();
       adapter.setmValues(wifis);
       adapter.notifyDataSetChanged();
       updateEmptyView(wifis);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_mypoint_list, container, false);
        emptyView = view.findViewById(R.id.empty_view);
        recyclerView = view.findViewById(R.id.list);

        // Set the adapter
        if (recyclerView != null) {
            Context context = view.getContext();
            if (mColumnCount <= 1) {
                recyclerView.setLayoutManager(new LinearLayoutManager(context));
            } else {
                recyclerView.setLayoutManager(new GridLayoutManager(context, mColumnCount));
            }
            adapter = new MyWifiRecyclerViewAdapter(new ArrayList<>(),mListener,getActivity());
            recyclerView.setAdapter(adapter);
            updateEmptyView(new ArrayList<Wifi>());
        }
        return view;
    }

    private void updateEmptyView(List<Wifi> points) {
        if (emptyView == null || recyclerView == null) {
            return;
        }
        boolean empty = points == null || points.isEmpty();
        emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
    }


    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof OnListFragmentInteractionListener) {
            mListener = (OnListFragmentInteractionListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " must implement OnListFragmentInteractionListener");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        mListener = null;
    }

    public interface OnListFragmentInteractionListener {
        void onListFragmentInteraction(MyPoint item);
    }
}
