package com.example.local;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class LocalApiHandler {

    public static JSONObject handle(Context context, SQLiteDatabase db, JSONObject request) throws JSONException {
        String method = request.optString("method_name", "");
        switch (method) {
            case "get_app_details":
                return getAppDetails(context, db);
            case "get_home":
                return getHome(db);
            case "get_category":
                return getCategories(db, request.optInt("page", 1));
            case "get_channels_by_cat_id":
                return getChannelsByCategory(db, request.optString("cat_id"), request.optInt("page", 1));
            case "get_movies_by_lang_id":
                return getMoviesByLang(db, request.optString("lang_id"), request.optInt("page", 1));
            case "get_movies_by_gen_id":
                return getMoviesByGenre(db, request.optString("genre_id"), request.optInt("page", 1));
            case "get_single_movie":
                return getSingleMovie(db, request.optString("movie_id"));
            case "get_single_series":
                return getSingleSeries(db, request.optString("series_id"));
            case "get_episodes":
                return getEpisodes(db, request.optString("series_id"), request.optString("season_id"));
            case "get_single_channel":
                return getSingleChannel(db, request.optString("channel_id"));
            case "get_latest_movies":
                return getLatestMovies(db);
            case "get_latest_channels":
                return getLatestChannels(db);
            case "get_language":
                return listSimple(db, "language", new String[]{"id","language_name","language_background"});
            case "get_genre":
                return listSimple(db, "genre", new String[]{"id","genre_name","genre_image"});
            case "search_all":
                return searchAll(db, request.optString("search_text", request.optString("search", "")));
            case "get_search_movies":
                return searchMovies(db, request.optString("search_text", request.optString("search", "")));
            case "get_search_series":
                return searchSeries(db, request.optString("search_text", request.optString("search", "")));
            case "get_search_channels":
                return searchChannels(db, request.optString("search_text", request.optString("search", "")));
            case "get_user_comment":
                return getComments(db, request.optString("post_id"), request.optString("post_type", request.optString("type", "")));
            case "user_comment":
                return addComment(db, request);
            case "my_rating":
                return getMyRating(db, request);
            case "user_rating":
                return setUserRating(db, request);
            case "user_login":
                return userLogin(db, request);
            case "user_register":
                return userRegister(db, request);
            case "user_profile":
                return userProfile(db, request);
            case "user_profile_update":
                return userProfileUpdate(db, request);
            case "delete_user_account":
                return deleteUser(db, request);
            default:
                JSONObject root = new JSONObject();
                root.put("LIVETV", new JSONArray());
                return root;
        }
    }

    private static JSONObject getAppDetails(Context context, SQLiteDatabase db) throws JSONException {
        JSONObject root = new JSONObject();
        root.put("user_status", true);
        JSONArray arr = new JSONArray();
        Cursor c = db.rawQuery("SELECT package_name, banner_ad, interstital_ad, banner_ad_id, interstital_ad_id, publisher_id, interstital_ad_click, banner_ad_type, interstital_ad_type, wortise_app_id, app_name, app_logo, app_version, app_author, app_contact, app_email, app_website, app_description, app_privacy_policy FROM app_details LIMIT 1", null);
        if (c.moveToFirst()) {
            JSONObject obj = new JSONObject();
            obj.put("package_name", c.getString(0));
            obj.put("banner_ad", c.getInt(1) == 1);
            obj.put("interstital_ad", c.getInt(2) == 1);
            obj.put("banner_ad_id", c.getString(3));
            obj.put("interstital_ad_id", c.getString(4));
            obj.put("publisher_id", c.getString(5));
            obj.put("interstital_ad_click", c.getInt(6));
            obj.put("banner_ad_type", c.getString(7));
            obj.put("interstital_ad_type", c.getString(8));
            obj.put("wortise_app_id", c.getString(9));
            obj.put("app_name", c.getString(10));
            obj.put("app_logo", c.getString(11));
            obj.put("app_version", c.getString(12));
            obj.put("app_author", c.getString(13));
            obj.put("app_contact", c.getString(14));
            obj.put("app_email", c.getString(15));
            obj.put("app_website", c.getString(16));
            obj.put("app_description", c.getString(17));
            obj.put("app_privacy_policy", c.getString(18));
            arr.put(obj);
        }
        c.close();
        root.put("LIVETV", arr);
        return root;
    }

    private static JSONObject getHome(SQLiteDatabase db) throws JSONException {
        JSONObject root = new JSONObject();
        JSONObject home = new JSONObject();
        home.put("banner", queryToArray(db, "SELECT id, title, sub_title, slide_image, type FROM slider ORDER BY id DESC LIMIT 10", new String[]{"id","title","sub_title","slide_image","type"}));
        home.put("cat_list", queryToArray(db, "SELECT cid, category_name, category_image FROM category ORDER BY cid DESC LIMIT 10", new String[]{"cid","category_name","category_image"}));
        home.put("latest_movies", queryToArray(db, "SELECT id, movie_title, movie_poster, language_name, language_background FROM movies ORDER BY id DESC LIMIT 10", new String[]{"id","movie_title","movie_poster","language_name","language_background"}));
        home.put("tv_series", queryToArray(db, "SELECT id, series_name, series_poster FROM series ORDER BY id DESC LIMIT 10", new String[]{"id","series_name","series_poster"}));
        home.put("latest_channels", queryToArray(db, "SELECT id, channel_title, channel_thumbnail FROM channels ORDER BY id DESC LIMIT 10", new String[]{"id","channel_title","channel_thumbnail"}));
        root.put("LIVETV", home);
        return root;
    }

    private static JSONObject getCategories(SQLiteDatabase db, int page) throws JSONException {
        int limit = 20;
        int offset = (Math.max(page,1) - 1) * limit;
        JSONArray arr = queryToArray(db, "SELECT cid, category_name, category_image FROM category ORDER BY cid DESC LIMIT " + limit + " OFFSET " + offset, new String[]{"cid","category_name","category_image"});
        JSONObject root = new JSONObject();
        root.put("LIVETV", arr);
        return root;
    }

    private static JSONObject getChannelsByCategory(SQLiteDatabase db, String catId, int page) throws JSONException {
        int limit = 20;
        int offset = (Math.max(page,1) - 1) * limit;
        JSONArray arr = queryToArray(db, "SELECT id, channel_title, channel_thumbnail FROM channels WHERE cat_id = ? ORDER BY id DESC LIMIT " + limit + " OFFSET " + offset, new String[]{"id","channel_title","channel_thumbnail"}, new String[]{catId});
        JSONObject root = new JSONObject();
        root.put("LIVETV", arr);
        return root;
    }

    private static JSONObject getMoviesByLang(SQLiteDatabase db, String langId, int page) throws JSONException {
        int limit = 21;
        int offset = (Math.max(page,1) - 1) * limit;
        JSONArray arr = queryToArray(db, "SELECT id, movie_title, movie_poster, language_name, language_background FROM movies WHERE language_id = ? ORDER BY id DESC LIMIT " + limit + " OFFSET " + offset, new String[]{"id","movie_title","movie_poster","language_name","language_background"}, new String[]{langId});
        JSONObject root = new JSONObject();
        root.put("LIVETV", arr);
        return root;
    }

    private static JSONObject getMoviesByGenre(SQLiteDatabase db, String genreId, int page) throws JSONException {
        int limit = 21;
        int offset = (Math.max(page,1) - 1) * limit;
        JSONArray arr = queryToArray(db, "SELECT id, movie_title, movie_poster, language_name, language_background FROM movies_genre_view WHERE genre_id = ? ORDER BY id DESC LIMIT " + limit + " OFFSET " + offset, new String[]{"id","movie_title","movie_poster","language_name","language_background"}, new String[]{genreId});
        JSONObject root = new JSONObject();
        root.put("LIVETV", arr);
        return root;
    }

    private static JSONObject getSingleMovie(SQLiteDatabase db, String movieId) throws JSONException {
        JSONObject root = new JSONObject();
        JSONArray arr = new JSONArray();
        Cursor c = db.rawQuery("SELECT id, movie_title, movie_desc, movie_poster, movie_cover, total_views, rate_avg, language_id, language_name, language_background, movie_url, video_type, quality_status, subtitle_status, quality_480, quality_720, quality_1080 FROM movies WHERE id = ?", new String[]{movieId});
        if (c.moveToFirst()) {
            JSONObject obj = new JSONObject();
            obj.put("id", c.getString(0));
            obj.put("movie_title", c.getString(1));
            obj.put("movie_desc", c.getString(2));
            obj.put("movie_poster", c.getString(3));
            obj.put("movie_cover", c.getString(4));
            obj.put("total_views", c.getString(5));
            obj.put("rate_avg", c.getString(6));
            obj.put("language_id", c.getString(7));
            obj.put("language_name", c.getString(8));
            obj.put("language_background", c.getString(9));
            obj.put("movie_url", c.getString(10));
            obj.put("video_type", c.getString(11));
            obj.put("quality_status", c.getInt(12) == 1);
            obj.put("subtitle_status", c.getInt(13) == 1);
            obj.put("quality_480", c.getString(14));
            obj.put("quality_720", c.getString(15));
            obj.put("quality_1080", c.getString(16));

            obj.put("related", queryToArray(db, "SELECT m2.id, m2.movie_title, m2.movie_poster, m2.language_name, m2.language_background FROM movies_related mr JOIN movies m2 ON mr.rel_id = m2.id WHERE mr.movie_id = ? LIMIT 12", new String[]{"id","movie_title","movie_poster","language_name","language_background"}, new String[]{movieId}));
            obj.put("comments", queryToArray(db, "SELECT id, user_name, comment_text, comment_date FROM comments WHERE post_type = 'movie' AND post_id = ? ORDER BY id DESC LIMIT 20", new String[]{"id","user_name","comment_text","comment_date"}, new String[]{movieId}));
            obj.put("subtitles", queryToArray(db, "SELECT subtitle_id, language, subtitle_url FROM movie_subtitles WHERE movie_id = ? ORDER BY subtitle_id ASC", new String[]{"subtitle_id","language","subtitle_url"}, new String[]{movieId}));
            arr.put(obj);
        }
        c.close();
        root.put("LIVETV", arr);
        return root;
    }

    private static JSONObject getSingleSeries(SQLiteDatabase db, String seriesId) throws JSONException {
        JSONObject root = new JSONObject();
        JSONArray arr = new JSONArray();
        Cursor c = db.rawQuery("SELECT id, series_name, series_desc, series_poster, series_cover, total_views, rate_avg FROM series WHERE id = ?", new String[]{seriesId});
        if (c.moveToFirst()) {
            JSONObject obj = new JSONObject();
            obj.put("id", c.getString(0));
            obj.put("series_name", c.getString(1));
            obj.put("series_desc", c.getString(2));
            obj.put("series_poster", c.getString(3));
            obj.put("series_cover", c.getString(4));
            obj.put("total_views", c.getString(5));
            obj.put("rate_avg", c.getString(6));
            obj.put("seasons", queryToArray(db, "SELECT id, season_name FROM seasons WHERE series_id = ? ORDER BY id ASC", new String[]{"id","season_name"}, new String[]{seriesId}));
            obj.put("related", queryToArray(db, "SELECT s2.id, s2.series_name, s2.series_poster FROM series_related sr JOIN series s2 ON sr.rel_id = s2.id WHERE sr.series_id = ? LIMIT 12", new String[]{"id","series_name","series_poster"}, new String[]{seriesId}));
            obj.put("comments", queryToArray(db, "SELECT id, user_name, comment_text, comment_date FROM comments WHERE post_type = 'series' AND post_id = ? ORDER BY id DESC LIMIT 20", new String[]{"id","user_name","comment_text","comment_date"}, new String[]{seriesId}));
            arr.put(obj);
        }
        c.close();
        root.put("LIVETV", arr);
        return root;
    }

    private static JSONObject getEpisodes(SQLiteDatabase db, String seriesId, String seasonId) throws JSONException {
        JSONArray arr = queryToArray(db, "SELECT id, episode_title, episode_type, episode_url, episode_poster, quality_status, quality_480, quality_720, quality_1080 FROM episodes WHERE series_id = ? AND season_id = ? ORDER BY id ASC", new String[]{"id","episode_title","episode_type","episode_url","episode_poster","quality_status","quality_480","quality_720","quality_1080"}, new String[]{seriesId, seasonId});
        // For each episode, attach subtitles
        for (int i = 0; i < arr.length(); i++) {
            JSONObject ep = arr.getJSONObject(i);
            String epId = ep.getString("id");
            ep.put("subtitle_status", true);
            ep.put("subtitles", queryToArray(db, "SELECT subtitle_id, language, subtitle_url FROM episode_subtitles WHERE episode_id = ? ORDER BY subtitle_id ASC", new String[]{"subtitle_id","language","subtitle_url"}, new String[]{epId}));
        }
        JSONObject root = new JSONObject();
        root.put("LIVETV", arr);
        return root;
    }

    private static JSONObject getSingleChannel(SQLiteDatabase db, String channelId) throws JSONException {
        JSONObject root = new JSONObject();
        JSONArray arr = new JSONArray();
        Cursor c = db.rawQuery("SELECT id, channel_title, channel_url, channel_thumbnail, channel_desc, channel_type, rate_avg, cat_id, channel_poster, user_agent, user_agent_name, total_views FROM channels WHERE id = ?", new String[]{channelId});
        if (c.moveToFirst()) {
            JSONObject obj = new JSONObject();
            obj.put("id", c.getString(0));
            obj.put("channel_title", c.getString(1));
            obj.put("channel_url", c.getString(2));
            obj.put("channel_thumbnail", c.getString(3));
            obj.put("channel_desc", c.getString(4));
            obj.put("channel_type", c.getString(5));
            obj.put("rate_avg", c.getString(6));
            obj.put("cat_id", c.getString(7));
            obj.put("channel_poster", c.getString(8));
            obj.put("user_agent", c.getInt(9) == 1);
            obj.put("user_agent_name", c.getString(10));
            obj.put("total_views", c.getString(11));
            obj.put("related", queryToArray(db, "SELECT rc.rel_id AS rel_id, c.channel_title AS rel_channel_title, c.channel_thumbnail AS rel_channel_thumbnail FROM related_channels rc JOIN channels c ON rc.rel_id = c.id WHERE rc.channel_id = ? LIMIT 12", new String[]{"rel_id","rel_channel_title","rel_channel_thumbnail"}, new String[]{channelId}));
            obj.put("comments", queryToArray(db, "SELECT id, user_name, comment_text, comment_date FROM comments WHERE post_type = 'channel' AND post_id = ? ORDER BY id DESC LIMIT 20", new String[]{"id","user_name","comment_text","comment_date"}, new String[]{channelId}));
            arr.put(obj);
        }
        c.close();
        root.put("LIVETV", arr);
        return root;
    }

    private static JSONObject getLatestMovies(SQLiteDatabase db) throws JSONException {
        JSONArray arr = queryToArray(db, "SELECT id, movie_title, movie_poster, language_name, language_background FROM movies ORDER BY id DESC LIMIT 30", new String[]{"id","movie_title","movie_poster","language_name","language_background"});
        JSONObject root = new JSONObject();
        root.put("LIVETV", arr);
        return root;
    }

    private static JSONObject getLatestChannels(SQLiteDatabase db) throws JSONException {
        JSONArray arr = queryToArray(db, "SELECT id, channel_title, channel_thumbnail FROM channels ORDER BY id DESC LIMIT 30", new String[]{"id","channel_title","channel_thumbnail"});
        JSONObject root = new JSONObject();
        root.put("LIVETV", arr);
        return root;
    }

    private static JSONObject listSimple(SQLiteDatabase db, String table, String[] columns) throws JSONException {
        StringBuilder sb = new StringBuilder("SELECT ");
        for (int i = 0; i < columns.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(columns[i]);
        }
        sb.append(" FROM ").append(table).append(" ORDER BY 1 ASC");
        JSONArray arr = queryToArray(db, sb.toString(), columns);
        JSONObject root = new JSONObject();
        root.put("LIVETV", arr);
        return root;
    }

    private static JSONObject searchAll(SQLiteDatabase db, String q) throws JSONException {
        JSONObject root = new JSONObject();
        JSONObject obj = new JSONObject();
        obj.put("search_series", queryToArray(db, "SELECT id, series_name, series_poster FROM series WHERE series_name LIKE ?", new String[]{"id","series_name","series_poster"}, new String[]{like(q)}));
        obj.put("search_movies", queryToArray(db, "SELECT id, movie_title, movie_poster, language_name, language_background FROM movies WHERE movie_title LIKE ?", new String[]{"id","movie_title","movie_poster","language_name","language_background"}, new String[]{like(q)}));
        obj.put("search_channels", queryToArray(db, "SELECT id, channel_title, channel_thumbnail FROM channels WHERE channel_title LIKE ?", new String[]{"id","channel_title","channel_thumbnail"}, new String[]{like(q)}));
        root.put("LIVETV", obj);
        return root;
    }

    private static JSONObject searchMovies(SQLiteDatabase db, String q) throws JSONException {
        JSONArray arr = queryToArray(db, "SELECT id, movie_title, movie_poster, language_name, language_background FROM movies WHERE movie_title LIKE ?", new String[]{"id","movie_title","movie_poster","language_name","language_background"}, new String[]{like(q)});
        JSONObject root = new JSONObject();
        root.put("LIVETV", arr);
        return root;
    }

    private static JSONObject searchSeries(SQLiteDatabase db, String q) throws JSONException {
        JSONArray arr = queryToArray(db, "SELECT id, series_name, series_poster FROM series WHERE series_name LIKE ?", new String[]{"id","series_name","series_poster"}, new String[]{like(q)});
        JSONObject root = new JSONObject();
        root.put("LIVETV", arr);
        return root;
    }

    private static JSONObject searchChannels(SQLiteDatabase db, String q) throws JSONException {
        JSONArray arr = queryToArray(db, "SELECT id, channel_title, channel_thumbnail FROM channels WHERE channel_title LIKE ?", new String[]{"id","channel_title","channel_thumbnail"}, new String[]{like(q)});
        JSONObject root = new JSONObject();
        root.put("LIVETV", arr);
        return root;
    }

    private static JSONObject getComments(SQLiteDatabase db, String postId, String postType) throws JSONException {
        JSONArray arr = queryToArray(db, "SELECT id, user_name, comment_text, comment_date FROM comments WHERE post_id = ? AND post_type = ? ORDER BY id DESC", new String[]{"id","user_name","comment_text","comment_date"}, new String[]{postId, postType});
        JSONObject root = new JSONObject();
        root.put("LIVETV", arr);
        return root;
    }

    private static JSONObject addComment(SQLiteDatabase db, JSONObject request) throws JSONException {
        String postId = request.optString("post_id");
        String postType = request.optString("post_type", request.optString("type", ""));
        String name = request.optString("user_name", "Guest");
        String text = request.optString("comment_text", request.optString("comment", ""));
        db.execSQL("INSERT INTO comments (post_id, post_type, user_name, comment_text, comment_date) VALUES (?, ?, ?, ?, strftime('%Y-%m-%d','now'))", new Object[]{postId, postType, name, text});
        JSONObject obj = new JSONObject();
        obj.put("success", "1");
        obj.put("msg", "Comment posted");
        JSONArray arr = new JSONArray();
        arr.put(obj);
        JSONObject root = new JSONObject();
        root.put("LIVETV", arr);
        return root;
    }

    private static JSONObject getMyRating(SQLiteDatabase db, JSONObject request) throws JSONException {
        String postId = request.optString("post_id");
        String userId = request.optString("user_id");
        String type = request.optString("type");
        Cursor c = db.rawQuery("SELECT rate FROM ratings WHERE post_id = ? AND user_id = ? AND post_type = ?", new String[]{postId, userId, type});
        JSONObject obj = new JSONObject();
        if (c.moveToFirst()) {
            obj.put("success", "1");
            obj.put("user_rate", c.getString(0));
        } else {
            obj.put("success", "0");
        }
        c.close();
        JSONArray arr = new JSONArray();
        arr.put(obj);
        JSONObject root = new JSONObject();
        root.put("LIVETV", arr);
        return root;
    }

    private static JSONObject setUserRating(SQLiteDatabase db, JSONObject request) throws JSONException {
        String postId = request.optString("post_id");
        String userId = request.optString("user_id");
        String type = request.optString("type");
        String rate = request.optString("rate", "0");
        db.execSQL("INSERT OR REPLACE INTO ratings (post_id, user_id, post_type, rate) VALUES (?, ?, ?, ?)", new Object[]{postId, userId, type, rate});
        JSONObject obj = new JSONObject();
        obj.put("success", "1");
        obj.put("msg", "Rating submitted");
        obj.put("rate_avg", rate);
        JSONArray arr = new JSONArray();
        arr.put(obj);
        JSONObject root = new JSONObject();
        root.put("LIVETV", arr);
        return root;
    }

    private static JSONObject userLogin(SQLiteDatabase db, JSONObject request) throws JSONException {
        String email = request.optString("email");
        String password = request.optString("password");
        Cursor c = db.rawQuery("SELECT id, name FROM users WHERE email = ? AND password = ?", new String[]{email, password});
        JSONObject obj = new JSONObject();
        if (c.moveToFirst()) {
            obj.put("success", 1);
            obj.put("msg", "Login success");
            obj.put("user_id", c.getString(0));
            obj.put("name", c.getString(1));
            obj.put("email", email);
        } else {
            obj.put("success", 0);
            obj.put("msg", "Invalid credentials");
        }
        c.close();
        JSONArray arr = new JSONArray();
        arr.put(obj);
        JSONObject root = new JSONObject();
        root.put("LIVETV", arr);
        return root;
    }

    private static JSONObject userRegister(SQLiteDatabase db, JSONObject request) throws JSONException {
        String name = request.optString("name");
        String email = request.optString("email");
        String password = request.optString("password");
        db.execSQL("INSERT INTO users (name, email, password) VALUES (?, ?, ?)", new Object[]{name, email, password});
        JSONObject obj = new JSONObject();
        obj.put("success", 1);
        obj.put("msg", "Registration success");
        JSONArray arr = new JSONArray();
        arr.put(obj);
        JSONObject root = new JSONObject();
        root.put("LIVETV", arr);
        return root;
    }

    private static JSONObject userProfile(SQLiteDatabase db, JSONObject request) throws JSONException {
        String userId = request.optString("user_id");
        Cursor c = db.rawQuery("SELECT id, name, email, phone FROM users WHERE id = ?", new String[]{userId});
        JSONArray arr = new JSONArray();
        if (c.moveToFirst()) {
            JSONObject obj = new JSONObject();
            obj.put("user_id", c.getString(0));
            obj.put("name", c.getString(1));
            obj.put("email", c.getString(2));
            obj.put("phone", c.getString(3));
            obj.put("success", 1);
            arr.put(obj);
        }
        c.close();
        JSONObject root = new JSONObject();
        root.put("LIVETV", arr);
        return root;
    }

    private static JSONObject userProfileUpdate(SQLiteDatabase db, JSONObject request) throws JSONException {
        String userId = request.optString("user_id");
        String name = request.optString("name");
        String email = request.optString("email");
        String phone = request.optString("phone");
        db.execSQL("UPDATE users SET name = ?, email = ?, phone = ? WHERE id = ?", new Object[]{name, email, phone, userId});
        JSONObject obj = new JSONObject();
        obj.put("success", 1);
        obj.put("msg", "Profile updated");
        JSONArray arr = new JSONArray();
        arr.put(obj);
        JSONObject root = new JSONObject();
        root.put("LIVETV", arr);
        return root;
    }

    private static JSONObject deleteUser(SQLiteDatabase db, JSONObject request) throws JSONException {
        String userId = request.optString("user_id");
        db.execSQL("DELETE FROM users WHERE id = ?", new Object[]{userId});
        JSONObject obj = new JSONObject();
        obj.put("success", 1);
        obj.put("msg", "Account deleted");
        JSONArray arr = new JSONArray();
        arr.put(obj);
        JSONObject root = new JSONObject();
        root.put("LIVETV", arr);
        return root;
    }

    private static JSONArray queryToArray(SQLiteDatabase db, String sql, String[] keys) throws JSONException {
        return queryToArray(db, sql, keys, null);
    }

    private static JSONArray queryToArray(SQLiteDatabase db, String sql, String[] keys, String[] args) throws JSONException {
        JSONArray arr = new JSONArray();
        Cursor c = args == null ? db.rawQuery(sql, null) : db.rawQuery(sql, args);
        try {
            while (c.moveToNext()) {
                JSONObject obj = new JSONObject();
                for (int i = 0; i < keys.length; i++) {
                    obj.put(keys[i], c.getString(i));
                }
                arr.put(obj);
            }
        } finally {
            c.close();
        }
        return arr;
    }

    private static String like(String q) {
        return "%" + q + "%";
    }
}

