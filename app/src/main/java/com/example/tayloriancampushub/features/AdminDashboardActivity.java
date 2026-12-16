package com.example.tayloriancampushub.features;

import android.content.Intent;import android.os.Bundle;import androidx.recyclerview.widget.LinearLayoutManager;import androidx.recyclerview.widget.RecyclerView;import android.widget.TextView;
import com.example.tayloriancampushub.R;import com.example.tayloriancampushub.SessionManager;import com.example.tayloriancampushub.adapters.EventAdapter;import com.example.tayloriancampushub.adapters.UserAdapter;import com.example.tayloriancampushub.models.Event;import com.example.tayloriancampushub.models.User;

public class AdminDashboardActivity extends ScreenActivity {
 private EventAdapter events;private UserAdapter users;
 @Override protected void onCreate(Bundle s){super.onCreate(s);if(!allow(SessionManager.ADMIN))return;setContentView(R.layout.activity_admin_dashboard);db=new com.example.tayloriancampushub.database.DatabaseHelper(this);RecyclerView eventList=findViewById(R.id.adminEventsRecycler),userList=findViewById(R.id.adminUsersRecycler);eventList.setLayoutManager(new LinearLayoutManager(this));userList.setLayoutManager(new LinearLayoutManager(this));events=new EventAdapter(this::openEvent);users=new UserAdapter((u,status)->changeStatus(u,status));eventList.setAdapter(events);userList.setAdapter(users);findViewById(R.id.adminOrganiserAccounts).setOnClickListener(v->open(OrganizerAccountsActivity.class));findViewById(R.id.adminUserAccounts).setOnClickListener(v->open(ManageUserAccountsActivity.class));findViewById(R.id.adminReviewBooths).setOnClickListener(v->open(BoothRentalReviewActivity.class));findViewById(R.id.logoutButton).setOnClickListener(v->logout());updateSummary();}
 @Override protected void onResume(){super.onResume();if(events!=null){events.submit(db.getAllEvents());users.submit(db.getAllUsers("","Active",""));updateSummary();}}
 private void updateSummary(){TextView t=findViewById(R.id.adminSummaryText);if(t!=null)t.setText("Organiser accounts: "+db.getAllUsers(SessionManager.ORGANIZER,"","").size()+"  |  Students: "+db.getAllUsers(SessionManager.STUDENT,"","").size()+"  |  Booth owners: "+db.getAllUsers(SessionManager.OWNER,"","").size()+"  |  Events: "+db.getAllEvents().size());}
 private void changeStatus(User u,String status){if(u.getUserId()==SessionManager.userId(this)){toast("You cannot block your own active admin account.");return;}if(db.updateUserStatus(u.getUserId(),status)){toast("Account status updated.");onResume();}else toast("Could not update that account.");}
 private void openEvent(Event e){Intent i=new Intent(this,EventDetailsActivity.class);i.putExtra(EventDetailsActivity.EXTRA_EVENT_ID,e.getEventId());startActivity(i);}
}


