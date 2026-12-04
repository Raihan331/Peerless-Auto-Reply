<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="#F5F5F5"
    android:padding="15dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:background="#075E54"
            android:orientation="vertical"
            android:padding="16dp"
            android:layout_marginBottom="15dp">

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="PEERLESS Auto Reply"
                android:textColor="#FFFFFF"
                android:textSize="22sp"
                android:textStyle="bold" />

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="Powered by PEERLESS • Rayhan Mustakim"
                android:textColor="#D9FDD3"
                android:textSize="13sp"
                android:layout_marginTop="4dp" />
        </LinearLayout>

        <Button
            android:id="@+id/btnPermission"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="1. Notification Permission দিন (ক্লিক করেন)" />

        <Switch
            android:id="@+id/switchOn"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Bot ON / OFF"
            android:checked="true"
            android:layout_marginTop="15dp" />

        <EditText
            android:id="@+id/keywordInput"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:hint="Keyword - যেমন: price, dam"
            android:background="@android:drawable/edit_text"
            android:padding="12dp"
            android:layout_marginTop="15dp" />

        <EditText
            android:id="@+id/replyInput"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:hint="Reply - যেমন: দাম ৳280"
            android:background="@android:drawable/edit_text"
            android:padding="12dp"
            android:minLines="3" />

        <Button
            android:id="@+id/btnAdd"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="+ নিয়ম যোগ করেন"
            android:backgroundTint="#25D366"
            android:textColor="#FFFFFF"
            android:layout_marginTop="10dp" />

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="আপনার নিয়মগুলা:"
            android:textStyle="bold"
            android:textSize="18sp"
            android:layout_marginTop="20dp"
            android:layout_marginBottom="10dp" />

        <LinearLayout
            android:id="@+id/listLayout"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical" />

        <TextView
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="© PEERLESS | Developed by Rayhan Mustakim"
            android:gravity="center"
            android:textColor="#777777"
            android:textSize="12sp"
            android:layout_marginTop="25dp"
            android:layout_marginBottom="10dp" />

    </LinearLayout>
</ScrollView>
