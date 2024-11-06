/*
 * Copyright (C) 2015 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.droidlogic.tv.extras.parental.utils;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.text.TextUtils;
import android.util.AtomicFile;
import android.util.Log;
import android.util.Xml;

import com.droidlogic.tv.extras.parental.ContentRatingSystem;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;


public class DroidContentRatingsParser {
    private static final String TAG = "DroidContentRatingsParser";

    public static final String DOMAIN_RRT_RATINGS = "com.android.tv";
    public static final int FIXED_REGION_lEVEL_2 = 1;

    private static final String AUTHORITY = "com.droidlogic.database";
    private static final String TABLENAME = "tv_rrt";
    private static final Uri mUri = Uri.parse("content://" + AUTHORITY + "/" + TABLENAME);
    private static final String COLUMN_VERSION_NUM = "version_num";
    private static final String COLUMN_REGION_NAME = "region5_name";
    private static final String COLUMN_DIMENSION_NAME = "dimension_name";
    private static final String COLUMN_RATING_TEXT = "level_rating_text";

    public static final String[] PROJECTION = {
            COLUMN_VERSION_NUM,
            COLUMN_REGION_NAME,
            COLUMN_DIMENSION_NAME,
            COLUMN_RATING_TEXT
    };

    //private final Context mContext;
    //private Resources mResources;
    private String mXmlVersionCode;
    private final Object mLock = new Object();

    private AtomicFile mAtomicFile_t;
    private Context mContext;
    private ContentResolver mContentResolver;
    public DroidContentRatingsParser(Context context) {
        mContext = context;
        mContentResolver = mContext.getContentResolver();
    }

    private int getIntFromCursor(Cursor cursor, String key) {
        int value = -1;
        int index = cursor.getColumnIndex(key);
        if (index > -1) {
            value = cursor.getInt(index);
        }
        return value;
    }

    private String getStringFromCursor(Cursor cursor, String key) {
        String value = null;
        int index = cursor.getColumnIndex(key);
        if (index > -1) {
            value = cursor.getString(index);
        }
        return value;
    }

    private void addRating(List<ContentRatingSystemT> list, int version, String name, String country, String rating) {
        if (list == null) {
            return;
        }
        ContentRatingSystemT ratingSystem = null;
        for (ContentRatingSystemT r:list) {
            if (r != null) {
                String n = r.getName();
                if (TextUtils.equals(n, name)) {
                    ratingSystem = r;
                    break;
                }
            }
        }
        if (ratingSystem == null) {
            ratingSystem = new ContentRatingSystemT();
            ratingSystem.setCountry(country);
            ratingSystem.setName(name);
            ratingSystem.setRegion(version);
            list.add(ratingSystem);
        }
        List<RatingDefinition> ratings = ratingSystem.getRatingDefinitions();
        boolean hasRating = false;
        for (RatingDefinition r:ratings) {
            if (r != null) {
                if (TextUtils.equals(r.getTitle(), rating)) {
                    hasRating = true;
                    break;
                }
            }
        }
        if (hasRating == false) {
            RatingDefinition r = new RatingDefinition();
            r.setTitle(rating);
            r.setDescription(rating);
            ratingSystem.addRatingBuilder(r);
        }
    }

    public synchronized List<ContentRatingSystemT> load_t() {
        List<ContentRatingSystemT> list = new ArrayList<>();
        Cursor cursor;
        try {
            cursor = mContentResolver.query(mUri, PROJECTION, null, null, null);
            while (cursor != null && cursor.moveToNext()) {
                int version = getIntFromCursor(cursor, COLUMN_VERSION_NUM);
                String name = getStringFromCursor(cursor, COLUMN_DIMENSION_NAME);
                String country = getStringFromCursor(cursor, COLUMN_REGION_NAME);
                String rating = getStringFromCursor(cursor, COLUMN_RATING_TEXT);
                addRating(list, version, name, country, rating);
            }
            return list;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public class ContentRatingSystemT {
        private String mName;
        private String mCountry;
        private int mRegion;
        private final List<RatingDefinition> mRatings =  new ArrayList<>();

        public void ContentRatingSystemT(){
        }

        public void setName(String name) {
        if (name == null || name.equals(""))
             mName = "NULL";
             else
             mName = name;
        }

        public void setCountry(String country) {
        if (country == null || country.equals(""))
            mCountry = "NULL";
        else
            mCountry = country;
        }

        public void setRegion(int region) {
            mRegion = region;
        }

        public int getRegion() {
            return mRegion;
        }

        public String getName() {
            return mName;
        }
        public String getCountry() {
            return mCountry;
        }
        public void addRatingBuilder(RatingDefinition rating) {
            if (mRatings == null) {
                Log.d(TAG,"addRatingBuilder,mRating is NULL");
                return;
            }
            mRatings.add(rating);
        }
        public List<RatingDefinition> getRatingDefinitions() {
            return mRatings;
        }
        public String toString(){
        String s = "Name:"+mName+",Country:" + mCountry + "\n RatingDefinition : \n";
        for (RatingDefinition rating : mRatings)
            s = s + rating.toString();
            return s;
        }

        public void clear() {
        mRatings.clear();
        }
    }

    public class RatingDefinition {
        private String mTitle;
        private String mDescription;
        public void RatingDefinition(){
        }

        public void setTitle(String name) {
            if (name == null || name.equals(""))
                mTitle = "NULL";
            else
                mTitle = name;
        }
        public void setDescription(String description) {
            if (description == null || description.equals(""))
                mDescription = "NULL";
            else
                mDescription = description;
        }
            public String getTitle() {
                return mTitle;
            }
        public String getDescription() {
            return mDescription;
        }

        public String toString(){
            String s = "    Title:" + mTitle + ",Description:" + mDescription+"\n";
            return s;
        }
    }
}
