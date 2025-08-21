-- Core reference tables
CREATE TABLE IF NOT EXISTS app_details (
  package_name TEXT,
  banner_ad INTEGER,
  interstital_ad INTEGER,
  banner_ad_id TEXT,
  interstital_ad_id TEXT,
  publisher_id TEXT,
  interstital_ad_click INTEGER,
  banner_ad_type TEXT,
  interstital_ad_type TEXT,
  wortise_app_id TEXT,
  app_name TEXT,
  app_logo TEXT,
  app_version TEXT,
  app_author TEXT,
  app_contact TEXT,
  app_email TEXT,
  app_website TEXT,
  app_description TEXT,
  app_privacy_policy TEXT
);

CREATE TABLE IF NOT EXISTS category (
  cid INTEGER PRIMARY KEY,
  category_name TEXT,
  category_image TEXT
);

CREATE TABLE IF NOT EXISTS language (
  id INTEGER PRIMARY KEY,
  language_name TEXT,
  language_background TEXT
);

CREATE TABLE IF NOT EXISTS genre (
  id INTEGER PRIMARY KEY,
  genre_name TEXT,
  genre_image TEXT
);

CREATE TABLE IF NOT EXISTS movies (
  id INTEGER PRIMARY KEY,
  movie_title TEXT,
  movie_desc TEXT,
  movie_poster TEXT,
  movie_cover TEXT,
  total_views TEXT,
  rate_avg TEXT,
  language_id INTEGER,
  language_name TEXT,
  language_background TEXT,
  movie_url TEXT,
  video_type TEXT,
  quality_status INTEGER,
  subtitle_status INTEGER,
  quality_480 TEXT,
  quality_720 TEXT,
  quality_1080 TEXT
);

CREATE TABLE IF NOT EXISTS movies_related (
  movie_id INTEGER,
  rel_id INTEGER
);

CREATE TABLE IF NOT EXISTS movie_subtitles (
  subtitle_id INTEGER PRIMARY KEY AUTOINCREMENT,
  movie_id INTEGER,
  language TEXT,
  subtitle_url TEXT
);

CREATE TABLE IF NOT EXISTS series (
  id INTEGER PRIMARY KEY,
  series_name TEXT,
  series_desc TEXT,
  series_poster TEXT,
  series_cover TEXT,
  total_views TEXT,
  rate_avg TEXT
);

CREATE TABLE IF NOT EXISTS series_related (
  series_id INTEGER,
  rel_id INTEGER
);

CREATE TABLE IF NOT EXISTS seasons (
  id INTEGER PRIMARY KEY,
  series_id INTEGER,
  season_name TEXT
);

CREATE TABLE IF NOT EXISTS episodes (
  id INTEGER PRIMARY KEY,
  series_id INTEGER,
  season_id INTEGER,
  episode_title TEXT,
  episode_type TEXT,
  episode_url TEXT,
  episode_poster TEXT,
  quality_status INTEGER,
  quality_480 TEXT,
  quality_720 TEXT,
  quality_1080 TEXT
);

CREATE TABLE IF NOT EXISTS episode_subtitles (
  subtitle_id INTEGER PRIMARY KEY AUTOINCREMENT,
  episode_id INTEGER,
  language TEXT,
  subtitle_url TEXT
);

CREATE TABLE IF NOT EXISTS channels (
  id INTEGER PRIMARY KEY,
  channel_title TEXT,
  channel_url TEXT,
  channel_thumbnail TEXT,
  channel_desc TEXT,
  channel_type TEXT,
  rate_avg TEXT,
  cat_id INTEGER,
  channel_poster TEXT,
  user_agent INTEGER,
  user_agent_name TEXT,
  total_views TEXT
);

CREATE TABLE IF NOT EXISTS related_channels (
  channel_id INTEGER,
  rel_id INTEGER
);

CREATE TABLE IF NOT EXISTS comments (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  post_id TEXT,
  post_type TEXT,
  user_name TEXT,
  comment_text TEXT,
  comment_date TEXT
);

CREATE TABLE IF NOT EXISTS ratings (
  post_id TEXT,
  user_id TEXT,
  post_type TEXT,
  rate TEXT,
  PRIMARY KEY (post_id, user_id, post_type)
);

CREATE TABLE IF NOT EXISTS slider (
  id INTEGER PRIMARY KEY,
  title TEXT,
  sub_title TEXT,
  slide_image TEXT,
  type TEXT
);

CREATE TABLE IF NOT EXISTS users (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  name TEXT,
  email TEXT UNIQUE,
  phone TEXT,
  password TEXT
);

-- Convenience view for movies by genre (expects junction table movies_genre)
CREATE TABLE IF NOT EXISTS movies_genre (
  movie_id INTEGER,
  genre_id INTEGER
);

CREATE VIEW IF NOT EXISTS movies_genre_view AS
SELECT m.id AS id, m.movie_title, m.movie_poster, m.language_name, m.language_background, mg.genre_id
FROM movies m JOIN movies_genre mg ON m.id = mg.movie_id;

