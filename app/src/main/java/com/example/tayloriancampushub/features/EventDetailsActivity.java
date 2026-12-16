package com.example.tayloriancampushub.features;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.tayloriancampushub.R;
import com.example.tayloriancampushub.SessionManager;
import com.example.tayloriancampushub.adapters.JobAdapter;
import com.example.tayloriancampushub.models.Event;
import com.example.tayloriancampushub.models.Job;
import java.util.List;

public class EventDetailsActivity extends ScreenActivity {
    public static final String EXTRA_EVENT_ID="event_id";
    private int eventId; private Event event;
    @Override protected void onCreate(Bundle state){super.onCreate(state);setContentView(R.layout.activity_event_details);db=new com.example.tayloriancampushub.database.DatabaseHelper(this);
        eventId=getIntent().getIntExtra(EXTRA_EVENT_ID,-1);event=db.getEventById(eventId);if(event==null){toast("That event is no longer available.");finish();return;}
        setText(R.id.title_activity_event_details,event.getTitle());setText(R.id.eventSummaryTitle,event.getTitle());setText(R.id.subtitle_activity_event_details,event.getCategory());
        if(event.getBannerUri()!=null&&!event.getBannerUri().isEmpty()){try{((android.widget.ImageView)findViewById(R.id.eventBanner)).setImageURI(Uri.parse(event.getBannerUri()));}catch(Exception ignored){}}
        setText(R.id.eventDateText,join(event.getStartDate(),event.getStartTime(),event.getEndDate(),event.getEndTime()));setLeadingIcon(R.id.eventDateText,R.drawable.ic_event_date);setText(R.id.eventLocationText,event.getLocation());setLeadingIcon(R.id.eventLocationText,R.drawable.ic_event_location);setText(R.id.eventDescriptionText,event.getDescription());setText(R.id.eventCategoryText,"Category: "+event.getCategory());
        setText(R.id.eventBoothCapacityText,"Booth capacity: "+event.getBoothCapacity());setText(R.id.eventStatus,event.isApplicationOpen()?"Applications open":event.getStatus());
        RecyclerView jobs=findViewById(R.id.eventJobsRecycler);jobs.setVisibility(View.GONE);jobs.setLayoutManager(new LinearLayoutManager(this));JobAdapter jobAdapter=new JobAdapter(this::openJob);jobs.setAdapter(jobAdapter);jobAdapter.submit(db.getJobsByEvent(eventId));
        findViewById(R.id.eventApplyBooth).setOnClickListener(v->{if(!SessionManager.isLoggedIn(this)){AuthPrompt.showForApplication(this,AuthActivity.CONTINUE_APPLY_BOOTH,eventId);return;}if(!SessionManager.sameRole(SessionManager.role(this),SessionManager.STUDENT)&&!SessionManager.sameRole(SessionManager.role(this),SessionManager.OWNER)){toast("Only students and booth owners can apply for booths.");return;}open(BoothApplicationActivity.class,EXTRA_EVENT_ID,eventId);});
        com.google.android.material.button.MaterialButtonToggleGroup tabs=findViewById(R.id.eventTabsGroup);tabs.check(R.id.eventTabOverview);tabs.addOnButtonCheckedListener((group,checkedId,isChecked)->{if(!isChecked)return;int target=checkedId==R.id.eventTabJobs?R.id.eventJobsRecycler:checkedId==R.id.eventTabBooths?R.id.eventApplyBooth:R.id.eventSummaryCard;jobs.setVisibility(checkedId==R.id.eventTabJobs?View.VISIBLE:View.GONE);View section=findViewById(target);if(section!=null){androidx.core.widget.NestedScrollView pageScroll=findViewById(R.id.scroll_activity_event_details);pageScroll.post(()->pageScroll.smoothScrollTo(0,section.getTop()));}});findViewById(R.id.eventViewJobs).setOnClickListener(v->tabs.check(R.id.eventTabJobs));
        findViewById(R.id.eventMapButton).setOnClickListener(v->{Intent i=new Intent(this,com.example.tayloriancampushub.features.EventMapActivity.class);i.putExtra(EXTRA_EVENT_ID,event.getEventId());i.putExtra("event_title",event.getTitle());i.putExtra("event_location",event.getLocation());startActivity(i);});
        View edit=findViewById(R.id.eventEditButton);if(edit!=null){boolean owner=SessionManager.sameRole(SessionManager.role(this),SessionManager.ORGANIZER)&&event.getOrganizerId()==SessionManager.userId(this);boolean admin=SessionManager.sameRole(SessionManager.role(this),SessionManager.ADMIN);edit.setVisibility(owner||admin?View.VISIBLE:View.GONE);edit.setOnClickListener(v->open(CreateEventActivity.class,EXTRA_EVENT_ID,eventId));}
        View delete=findViewById(R.id.eventDeleteButton);if(delete!=null){boolean owner=SessionManager.sameRole(SessionManager.role(this),SessionManager.ORGANIZER)&&event.getOrganizerId()==SessionManager.userId(this);delete.setVisibility(owner?View.VISIBLE:View.GONE);delete.setOnClickListener(v->{if(db.deleteEvent(eventId,SessionManager.userId(this))){toast("Event deleted.");finish();}else toast("Could not delete this event.");});}
    }
    private void openJob(Job j){Intent i=new Intent(this,JobDetailsActivity.class);i.putExtra(JobDetailsActivity.EXTRA_JOB_ID,j.getJobId());startActivity(i);}
    private void requireLogin(){startActivity(new Intent(this,AuthActivity.class));toast("Please log in to apply.");}
    private void setText(int id,String value){TextView t=findViewById(id);if(t!=null)t.setText(value==null?"":value);}
    private void setLeadingIcon(int id,int drawableId){TextView view=findViewById(id);android.graphics.drawable.Drawable icon=getDrawable(drawableId);if(icon!=null){icon=icon.mutate();icon.setTint(getColor(R.color.campus_blue));view.setCompoundDrawablesRelativeWithIntrinsicBounds(icon,null,null,null);view.setCompoundDrawablePadding((int)(8*getResources().getDisplayMetrics().density));}}
    private static String join(String... values){StringBuilder b=new StringBuilder();for(String v:values)if(v!=null&&!v.trim().isEmpty()){if(b.length()>0)b.append("  |  ");b.append(v.trim());}return b.toString();}
}


