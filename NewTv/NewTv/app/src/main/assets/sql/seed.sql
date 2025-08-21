INSERT INTO app_details (
  package_name, banner_ad, interstital_ad, banner_ad_id, interstital_ad_id, publisher_id, interstital_ad_click, banner_ad_type, interstital_ad_type, wortise_app_id,
  app_name, app_logo, app_version, app_author, app_contact, app_email, app_website, app_description, app_privacy_policy
) VALUES (
  'com.example.livetvseries', 0, 0, '', '', '', 3, 'admob', 'admob', '',
  'Live TV (Offline)', '', '1.0', 'Your Company', '+1-000-000-0000', 'support@example.com', 'https://example.com', 'Offline demo description', 'This is a local privacy policy for the offline demo.'
);

-- Languages
INSERT INTO language (id, language_name, language_background) VALUES
  (1, 'English', '#FF5722'),
  (2, 'Spanish', '#3F51B5');

-- Genres
INSERT INTO genre (id, genre_name, genre_image) VALUES
  (1, 'Action', ''),
  (2, 'Drama', '');

-- Categories (for channels)
INSERT INTO category (cid, category_name, category_image) VALUES
  (1, 'News', ''),
  (2, 'Sports', '');

-- Slider
INSERT INTO slider (id, title, sub_title, slide_image, type) VALUES
  (1, 'Featured Movie', 'Top pick this week', '', 'movie'),
  (2, 'Popular Series', 'Binge now', '', 'series');

-- Movies
INSERT INTO movies (id, movie_title, movie_desc, movie_poster, movie_cover, total_views, rate_avg, language_id, language_name, language_background, movie_url, video_type, quality_status, subtitle_status, quality_480, quality_720, quality_1080) VALUES
  (101, 'Sample Movie', 'A demo offline movie description', '', '', '1000', '4.5', 1, 'English', '#FF5722', 'https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4', 'server_url', 1, 1, '', '', '');

-- Movies related
INSERT INTO movies_related (movie_id, rel_id) VALUES (101, 101);

-- Movie subtitles
INSERT INTO movie_subtitles (movie_id, language, subtitle_url) VALUES
  (101, 'English', 'https://bitdash-a.akamaihd.net/content/sintel/subtitles/subtitles_en.vtt');

-- Series
INSERT INTO series (id, series_name, series_desc, series_poster, series_cover, total_views, rate_avg) VALUES
  (201, 'Sample Series', 'Offline demo series', '', '', '2500', '4.2');

INSERT INTO series_related (series_id, rel_id) VALUES (201, 201);

INSERT INTO seasons (id, series_id, season_name) VALUES (301, 201, 'Season 1');

INSERT INTO episodes (id, series_id, season_id, episode_title, episode_type, episode_url, episode_poster, quality_status, quality_480, quality_720, quality_1080) VALUES
  (401, 201, 301, 'Episode 1', 'server_url', 'https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4', '', 1, '', '', '');

INSERT INTO episode_subtitles (episode_id, language, subtitle_url) VALUES
  (401, 'English', 'https://bitdash-a.akamaihd.net/content/sintel/subtitles/subtitles_en.vtt');

-- Channels
INSERT INTO channels (id, channel_title, channel_url, channel_thumbnail, channel_desc, channel_type, rate_avg, cat_id, channel_poster, user_agent, user_agent_name, total_views) VALUES
  (501, 'Sample Channel', 'https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8', '', 'A sample news channel', 'hls_url', '4.0', 1, '', 0, '', '900');

INSERT INTO related_channels (channel_id, rel_id) VALUES (501, 501);

-- Users
INSERT INTO users (name, email, password, phone) VALUES ('Demo User', 'user@example.com', '123456', '+1 111 222 3333');

-- Comments
INSERT INTO comments (post_id, post_type, user_name, comment_text, comment_date) VALUES
  ('101', 'movie', 'Alice', 'Great offline movie!', '2024-01-01'),
  ('201', 'series', 'Bob', 'Love this series!', '2024-01-02'),
  ('501', 'channel', 'Carol', 'Works fine offline', '2024-01-03');

-- Movies-Genres junction
INSERT INTO movies_genre (movie_id, genre_id) VALUES (101, 1);

