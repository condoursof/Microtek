package com.csplmrepair.microtek.ui.notice;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.csplmrepair.microtek.R;
import com.csplmrepair.microtek.data.local.SharedPere;
import com.csplmrepair.microtek.data.model.NoticeModel;
import com.csplmrepair.microtek.ui.utils.Cards;
import com.csplmrepair.microtek.ui.utils.GlideUtils;
import com.csplmrepair.microtek.ui.utils.SharedPrefs;
import com.csplmrepair.microtek.ui.utils.Utils;
import com.csplmrepair.microtek.ui.utils.WebApi;

import org.json.JSONObject;

import java.util.ArrayList;

public class NoticeBoardFragment extends Fragment {
    View rootView;
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;
    SharedPrefs sharedPrefs;
    private RecyclerView recyclerView;
    private RecyclerView.LayoutManager layoutManager;
    private Cards cards;
    private Context context;
    private ArrayList<NoticeModel> models;
    private ArrayList<JSONObject> arrayList;
    private RequestQueue requestQueue;
    private ImageView no_notice_img;
    private LinearLayout emptyView;

    public NoticeBoardFragment(){

    }
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             final Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.fragment_noticeboard, container, false);

        sharedPreferences = getActivity().getSharedPreferences("users", Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
        editor.putString("read","yes");
        editor.apply();
        sharedPrefs = new SharedPrefs(getContext());
        emptyView = rootView.findViewById(R.id.emptyView);
        no_notice_img = rootView.findViewById(R.id.no_notice_img);
        GlideUtils.loadGif(requireContext(),no_notice_img,R.drawable.speaker_gif);
        recyclerView = (RecyclerView) rootView.findViewById(R.id.recycler);
        models = new ArrayList<>();
        cards = new Cards(getContext(),models,getActivity());
        layoutManager = new LinearLayoutManager(getContext());
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setHasFixedSize(true);
        recyclerView.setItemAnimator(new DefaultItemAnimator());
        recyclerView.setAdapter(cards);

        requestQueue = Volley.newRequestQueue(getContext());

        networkCall();

        return rootView;
    }

    private void networkCall() {

        JsonArrayRequest jsonObjectRequest = new JsonArrayRequest(
                Request.Method.GET,
                SharedPere.Companion.getBaseUrl() + WebApi.NOTICE,
                response -> {

                    try {
                        models.clear();

                        for (int i = 0; i < response.length(); i++) {
                            JSONObject jsonObject = response.getJSONObject(i);

                            NoticeModel model = new NoticeModel();
                            model.setId(jsonObject.getString("id"));
                            model.setDate(jsonObject.getString("date"));
                            model.setMsg(jsonObject.getString("msg"));
                            model.setSubject(jsonObject.getString("subject"));

                            models.add(model);
                        }


                        cards.notifyDataSetChanged();


                        if (models.isEmpty()) {
                            recyclerView.setVisibility(View.GONE);
                            emptyView.setVisibility(View.VISIBLE);
                        } else {
                            recyclerView.setVisibility(View.VISIBLE);
                            emptyView.setVisibility(View.GONE);
                        }

                    } catch (Exception e) {
                        e.printStackTrace();

                        recyclerView.setVisibility(View.GONE);
                        emptyView.setVisibility(View.VISIBLE);
                    }

                },
                error -> {
                    recyclerView.setVisibility(View.GONE);
                    emptyView.setVisibility(View.VISIBLE);
                }
        );

        requestQueue.add(jsonObjectRequest);
    }

    @Override
    public void onResume() {
        super.onResume();
        Utils.checkSimValidation(getContext(),sharedPrefs);
    }
}
