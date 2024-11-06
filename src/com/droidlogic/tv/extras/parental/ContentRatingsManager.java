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

package com.droidlogic.tv.extras.parental;

import android.content.Context;
import android.database.ContentObserver;
import android.media.tv.TvContentRating;
import android.media.tv.TvContentRatingSystemInfo;
import android.media.tv.TvInputManager;
import android.net.Uri;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import android.util.Log;
import android.os.Looper;
import android.os.HandlerThread;

import com.droidlogic.tv.extras.parental.utils.DroidContentRatingsParser;
import com.droidlogic.tv.extras.parental.ContentRatingSystem.Order;
import com.droidlogic.tv.extras.parental.ContentRatingSystem.Rating;
import com.droidlogic.tv.extras.parental.ContentRatingSystem.SubRating;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.Nullable;


public class ContentRatingsManager {
    private final List<ContentRatingSystem> mContentRatingSystems = new ArrayList<>();
    private static final String TAG = "ContentRatingsManager";
    private final Context mContext;
    private final TvInputManager mTvInputManager;
    private ContentObserver mRRTContentObserver;
    private Handler mMsgHandler;
    private HandlerThread mHandlerThread;

     //add new definition
    public static String RATING_NO = "NoRating";
    //add for supporting rrt5
    private final List<ContentRatingSystem> mRRT5ContentRatingSystems = new ArrayList<>();
    private static final boolean mIsSupportRRT5 = true;
    public static  int EVENT_RRT_SCAN_START          = 1;
    public static  int EVENT_RRT_SCAN_END            = 3;
    private int mRRT5UpdateResult = EVENT_RRT_SCAN_END;
    private static final int MSG_GET_RRT5_RATING_LIST = 1001;

    public ContentRatingsManager(Context context) {
        mContext = context;
        this.mTvInputManager = (TvInputManager)context.getSystemService(Context.TV_INPUT_SERVICE);
        mHandlerThread = new HandlerThread("TvSettings_TvInput");
        mHandlerThread.start();
        mMsgHandler = new MsgHandler(mHandlerThread.getLooper());
    }

    public void registerRRTContentObserver() {
        mRRTContentObserver = new ContentObserver(mMsgHandler) {
            @Override
            public void onChange(boolean selfChange) {
                Log.i(TAG,"onChange");
                if (isSupportRRT5()) {
                    if (mMsgHandler.hasMessages(MSG_GET_RRT5_RATING_LIST)) {
                        mMsgHandler.removeMessages(MSG_GET_RRT5_RATING_LIST);
                    }
                    Message msg = mMsgHandler.obtainMessage(MSG_GET_RRT5_RATING_LIST,
                            (isRRT5updateSuccess() ? EVENT_RRT_SCAN_END : EVENT_RRT_SCAN_START), 0);
                    mMsgHandler.sendMessageDelayed(msg, 1000);
                }
            }
        };
        mContext.getContentResolver().registerContentObserver
                (Uri.parse("content://" + "com.droidlogic.database" + "/" + "tv_rrt"), true, mRRTContentObserver);
    }

    public void unRegisterRRTContentObserver() {
        mContext.getContentResolver().unregisterContentObserver(mRRTContentObserver);
    }

    public void update() {
        mContentRatingSystems.clear();
        ContentRatingsParser parser = new ContentRatingsParser(mContext);

        List<TvContentRatingSystemInfo> infos = mTvInputManager.getTvContentRatingSystemList();
        for (TvContentRatingSystemInfo info : infos) {
            List<ContentRatingSystem> list = parser.parse(info);
            if (list != null) {
                mContentRatingSystems.addAll(list);
            }
        }
        if (isSupportRRT5()) {
               Message msg = mMsgHandler.obtainMessage(MSG_GET_RRT5_RATING_LIST, (isRRT5updateSuccess() ? EVENT_RRT_SCAN_END : EVENT_RRT_SCAN_START), 0);
               mMsgHandler.sendMessage(msg);
        }
    }

    /** Returns the content rating system with the give ID. */
    @Nullable
    public ContentRatingSystem getContentRatingSystem(String contentRatingSystemId) {
        for (ContentRatingSystem ratingSystem : mContentRatingSystems) {
            if (TextUtils.equals(ratingSystem.getId(), contentRatingSystemId)) {
                return ratingSystem;
            }
        }
        return null;
    }

    /** Returns a new list of all content rating systems defined. */
    public List<ContentRatingSystem> getContentRatingSystems() {
        return new ArrayList<>(mContentRatingSystems);
    }

    /**
     * Returns the long name of a given content rating including descriptors (sub-ratings) that is
     * displayed to the user. For example, "TV-PG (L, S)".
     */

    public String getDisplayNameForRating(TvContentRating canonicalRating) {
        String name;
        if (canonicalRating == null) {
            return null;
        }
        if (!DroidContentRatingsParser.DOMAIN_RRT_RATINGS.equals(canonicalRating.getDomain())) {
            return getDisplayNameForVchipRating(canonicalRating);
        } else {
            name = getDisplayNameForRrt5Rating(canonicalRating);
        }
        // suitable name for different content rating systems
        if (name != null && canonicalRating.getMainRating().contains("DVB_")) {
            String mainRating = canonicalRating.getMainRating();
            String currentRatingSystem;
            try {
                int age = Integer.parseInt(mainRating.split("DVB_")[1]);
                List<TvContentRating> ratingList = mTvInputManager.getBlockedRatings();
                if (ratingList.size() == 0) {
                    return name;
                }

                currentRatingSystem = ratingList.get(ratingList.size() - 1).getRatingSystem();
                ContentRatingSystem system = getContentRatingSystem(
                        DroidContentRatingsParser.DOMAIN_RRT_RATINGS + "/" + currentRatingSystem);
                if (system != null) {
                    Log.i(TAG, "mainRating:" + mainRating + ", currentRatingSystem:" + currentRatingSystem);
                    String best = system.getRatedNameByAge(age);
                    if (!TextUtils.isEmpty(best) && !TextUtils.isDigitsOnly(best)) {
                        name = name.replace(mainRating, best);
                    }
                }
            } catch (Exception ignored) {
                return name;
            }
        }
        Log.i(TAG, "getDisplayNameForRating age::" + name);
        return name;
    }

    public String getDisplayNameForVchipRating(TvContentRating canonicalRating) {
        Rating rating = getRating(canonicalRating);
        if (rating == null) {
            return null;
        }
        List<SubRating> subRatings = getSubRatings(rating, canonicalRating);
        if (!subRatings.isEmpty()) {
            StringBuilder builder = new StringBuilder();
            for (SubRating subRating : subRatings) {
                builder.append(subRating.getTitle());
                builder.append(", ");
            }
            return rating.getTitle() + " (" + builder.substring(0, builder.length() - 2) + ")";
        }
        return rating.getTitle();
    }

    public String getDisplayNameForRrt5Rating(TvContentRating canonicalRating) {
        if (!(canonicalRating != null && DroidContentRatingsParser.DOMAIN_RRT_RATINGS.equals(canonicalRating.getDomain()))) {
            return null;
        }
        List<String> subRatings = canonicalRating.getSubRatings();
        StringBuilder builder = new StringBuilder();
        builder.append(canonicalRating.getMainRating());
        if (subRatings != null && !subRatings.isEmpty()) {
            for (String subRating : subRatings) {
                if (!TextUtils.isEmpty(subRating) && !TextUtils.equals("null", subRating)) {
                    builder.append("/");//to show  main ratings like "N/A"
                    builder.append(subRating);
                }
            }
        }
        return builder.toString();
    }

    private Rating getRating(TvContentRating canonicalRating) {
        if (canonicalRating == null || mContentRatingSystems == null) {
            return null;
        }
        for (ContentRatingSystem system : mContentRatingSystems) {
            if (system.getDomain().equals(canonicalRating.getDomain())
                    && system.getName().equals(canonicalRating.getRatingSystem())) {
                for (Rating rating : system.getRatings()) {
                    if (rating.getName().equals(canonicalRating.getMainRating())) {
                        return rating;
                    }
                }
            }
        }
        return null;
    }

    private List<SubRating> getSubRatings(Rating rating, TvContentRating canonicalRating) {
        List<SubRating> subRatings = new ArrayList<>();
        if (rating == null
                || rating.getSubRatings() == null
                || canonicalRating == null
                || canonicalRating.getSubRatings() == null) {
            return subRatings;
        }
        for (String subRatingString : canonicalRating.getSubRatings()) {
            for (SubRating subRating : rating.getSubRatings()) {
                if (subRating.getName().equals(subRatingString)) {
                    subRatings.add(subRating);
                    break;
                }
            }
        }
        return subRatings;
    }

    /**************************start: add for RRT5 ************************************/
    public List<ContentRatingSystem> getRRT5ContentRatingSystems() {
        return new ArrayList<>(mRRT5ContentRatingSystems);
    }

    public ContentRatingSystem getRRT5ContentRatingSystem(String contentRatingSystemId) {
        for (ContentRatingSystem contentRatingSystem : mRRT5ContentRatingSystems) {
            if (TextUtils.equals(contentRatingSystem.getId(), contentRatingSystemId)) {
                return contentRatingSystem;
            }
        }
        return null;
    }

    public boolean isSupportRRT5() {
        return mIsSupportRRT5;
    }
    public boolean isRRT5UpdateFinish() {
        //Log.w(TAG, "isRRT5UpdateFinish:"+mRRT5UpdateResult);
        if (mRRT5UpdateResult != EVENT_RRT_SCAN_END )
            return false;
        else
            return true;
    }

    public boolean isRRT5updateSuccess() {
        if (mRRT5UpdateResult == EVENT_RRT_SCAN_END)
            return true;
        else
            return false;
    }
    private class MsgHandler extends Handler  {
        private MsgHandler(Looper looper) {
            super(looper);
        }
        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case MSG_GET_RRT5_RATING_LIST:
                    if (msg.arg1 == EVENT_RRT_SCAN_START) {
                        Log.d(TAG, "handleMessage return as new update running!");
                        return;
                    }
                    List<ContentRatingSystem> list_custom = new ArrayList<>();
                    DroidContentRatingsParser parser_tv = new DroidContentRatingsParser(mContext);
                    List<DroidContentRatingsParser.ContentRatingSystemT> ratingSystems = parser_tv.load_t();
                    if (ratingSystems != null && ratingSystems.size() > 0) {
                        for (DroidContentRatingsParser.ContentRatingSystemT rating_system : ratingSystems) {
                            ContentRatingSystem.Builder builder = new ContentRatingSystem.Builder(mContext);
                            //if (rating_system.getRegion() < DroidContentRatingsParser.FIXED_REGION_lEVEL_2) {
                            //    continue;//not show fixed region
                            //}
                            builder.setName(rating_system.getName());
                            builder.addCountry(rating_system.getCountry());
                            List <DroidContentRatingsParser.RatingDefinition> ratingDefinitions = rating_system.getRatingDefinitions();
                            Order.Builder order_builder = new Order.Builder();
                            //Log.w(TAG, "ratingDefinitions size:"+ ratingDefinitions.size());
                            Log.w(TAG, "rating system name :"+ rating_system.getName());
                            for (DroidContentRatingsParser.RatingDefinition rating_definition : ratingDefinitions) {
                                Rating.Builder rating_builder = new Rating.Builder();
                                rating_builder.setName(rating_definition.getTitle());
                                rating_builder.setTitle(rating_definition.getTitle());
                                rating_builder.setDescription(rating_definition.getDescription());
                                rating_builder.setContentAgeHint(18);
                                builder.addRatingBuilder(rating_builder);
                                order_builder.addRatingName(rating_definition.getTitle());
                                Log.w(TAG, "rating definition title :"+ rating_definition.getTitle());
                            }
                            builder.addOrderBuilder(order_builder);
                            //builder.setDomain(ContentRatingsParser.DOMAIN_SYSTEM_RATINGS);
                            builder.setDomain(DroidContentRatingsParser.DOMAIN_RRT_RATINGS);
                            //Log.w(TAG, "list_custom add:"+ rating_system.toString());

                            list_custom.add(builder.build());
                        }
                      //Log.w(TAG, "list_custom size:"+ list_custom.size());
                        mRRT5ContentRatingSystems.clear();
                        if (list_custom != null) {
                            mRRT5ContentRatingSystems.addAll(list_custom);
                        }
                        Log.w(TAG, "rrt5 list update finish");
                    }
                    if ((Uri) msg.obj != null) {
                        mContext.getContentResolver().notifyChange((Uri) msg.obj, null);
                    }
                break;
            }
        }
    };

    public void updateRRT5(Uri data) {
        if (isSupportRRT5()) {
           Log.w(TAG, "updateRRT5 Uri : " + data);
           Message msg = mMsgHandler.obtainMessage(MSG_GET_RRT5_RATING_LIST, (isRRT5updateSuccess() ? EVENT_RRT_SCAN_END : EVENT_RRT_SCAN_START), 0, data);
           Uri uri = (Uri) msg.obj;
           Log.w(TAG, "updateRRT5 uri : " + uri);
           mMsgHandler.sendMessage(msg);
        }
    }
    /**************************end: add for RRT5 ************************************/
}
