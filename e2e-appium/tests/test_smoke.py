"""Black-box smoke tests: browse posts, open a post, use settings.

Posts are fetched from https://jsonplaceholder.typicode.com, so the emulator needs internet.
"""

from conftest import by_tag, by_text

POSTS_LIST = by_tag("posts:list")
FIRST_POST = by_tag("posts:item:1")
POST_DETAIL = by_tag("postDetail:content")
DETAIL_BACK = by_tag("postDetail:back")
NAV_POSTS = by_tag("nav:POSTS")
NAV_SETTINGS = by_tag("nav:SETTINGS")
SETTINGS_TELEMETRY = by_tag("settings:telemetry")
THEME_DARK = by_tag("settings:theme:DARK")


def test_launch_shows_posts_list(screen):
    assert screen.find(POSTS_LIST).is_displayed()
    assert screen.find(FIRST_POST).is_displayed()


def test_open_post_detail_and_go_back(screen):
    screen.tap(FIRST_POST)
    assert screen.find(POST_DETAIL).is_displayed()

    screen.tap(DETAIL_BACK)
    assert screen.find(POSTS_LIST).is_displayed()


def test_settings_toggle_theme_and_return(screen):
    screen.find(POSTS_LIST)
    screen.tap(NAV_SETTINGS)

    assert screen.find(SETTINGS_TELEMETRY).is_displayed()
    assert screen.find(by_text("Share usage and crash data")).is_displayed()

    # Compose exposes a selected radio-style row (Role.RadioButton) as checked, not selected.
    screen.tap(THEME_DARK)
    assert screen.wait_for_attribute(THEME_DARK, "checked", "true").is_displayed()

    screen.tap(NAV_POSTS)
    assert screen.find(POSTS_LIST).is_displayed()
