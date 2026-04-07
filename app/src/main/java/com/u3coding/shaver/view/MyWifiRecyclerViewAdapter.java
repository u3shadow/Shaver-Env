package com.u3coding.shaver.view;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.u3coding.shaver.R;
import com.u3coding.shaver.db.wifi.Wifi;

import java.util.List;

public class MyWifiRecyclerViewAdapter extends RecyclerView.Adapter<MyWifiRecyclerViewAdapter.ViewHolder> {

    private List<Wifi> mValues;
    private final MyPointFragment.OnListFragmentInteractionListener mListener;
    private Context context;

    public MyWifiRecyclerViewAdapter(List<Wifi> items, MyPointFragment.OnListFragmentInteractionListener listener, Context context) {
        mValues = items;
        mListener = listener;
        this.context = context;
    }
    public void setmValues(List<Wifi> points){
        mValues = points;
    }
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.fragment_mypoint, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(final ViewHolder holder, int position) {
        holder.mItem = mValues.get(position);
        String alias = mValues.get(position).getWifialias();
        String ssid = cleanSsid(mValues.get(position).getWifiname());
        holder.mTitleView.setText(alias);
        holder.mContentView.setText(context.getString(R.string.wifi_ssid_prefix, ssid));
        holder.mView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (null != mListener) {
                    Intent mIntent = new Intent(context,ConfigWifiActivity.class);
                    Bundle bundle = new Bundle();
                    bundle.putSerializable("wifi",holder.mItem);
                    mIntent.putExtras(bundle);
                    context.startActivity(mIntent);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return mValues.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        public final View mView;
        public final TextView mTitleView;
        public final TextView mContentView;
        public Wifi mItem;

        public ViewHolder(View view) {
            super(view);
            mView = view;
            mTitleView = view.findViewById(R.id.title);
            mContentView =view.findViewById(R.id.content);
        }

        @Override
        public String toString() {
            return super.toString() + " '" + mContentView.getText() + "'";
        }
    }

    private String cleanSsid(String ssid) {
        if (ssid == null) {
            return "";
        }
        return ssid.replace("\"", "");
    }
}
