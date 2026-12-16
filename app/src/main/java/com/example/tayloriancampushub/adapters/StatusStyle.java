package com.example.tayloriancampushub.adapters;
import android.widget.TextView;import com.example.tayloriancampushub.R;
public final class StatusStyle{private StatusStyle(){}public static void apply(TextView v,String value){String s=value==null?"Pending":value;v.setText(s);int bg=R.drawable.bg_status_pending,color=R.color.status_pending;if(s.equalsIgnoreCase("Accepted")||s.equalsIgnoreCase("Approved")||s.equalsIgnoreCase("Open")||s.equalsIgnoreCase("Published")||s.equalsIgnoreCase("Active")){bg=R.drawable.bg_status_accepted;color=R.color.status_accepted;}else if(s.equalsIgnoreCase("Rejected")||s.equalsIgnoreCase("Blocked")||s.equalsIgnoreCase("Inactive")||s.equalsIgnoreCase("Closed")){bg=R.drawable.bg_status_rejected;color=R.color.status_rejected;}v.setBackgroundResource(bg);v.setTextColor(v.getResources().getColor(color,v.getContext().getTheme()));}}


