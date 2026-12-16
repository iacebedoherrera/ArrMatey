# Inventario de internacionalización AM-05

Generado por `python3 scripts/localization_inventory.py --output docs/audits/AM-05-localization-inventory.md`. El inventario es determinista; la herramienta lee el catálogo MOKO y busca literales en los argumentos de los componentes de texto conocidos de Compose y SwiftUI.
Las notas que siguen al marcador de fin se conservan al regenerar el archivo.

## Recursos MOKO en inglés

| Tipo | Definiciones XML | Claves únicas | Claves con placeholders | Placeholders | Claves duplicadas |
| --- | ---: | ---: | ---: | ---: | --- |
| Cadenas | 1422 | 1393 | 70 | 77 | `active_streams`, `active_users`, `are_you_sure`, `bazarr`, `bazarr_description`, `color`, `confirm_delete_download_client`, `deleted`, `episode`, `error`, `failing_indexers`, `healthy_indexers`, `indexers`, `information`, `ip_address`, `last_activity`, `move_files`, `narrated_by`, `no`, `no_activity`, `no_history`, `none`, `password`, `popular_movies`, `popularity`, `seeders`, `view_customization`, `watch_time`, `yes` |
| Plurales | 22 | 22 | 22 | 46 | — |

Los IDs repetidos de `strings.xml` se conservan en este informe porque resolver su texto efectivo requiere una decisión de producto/código fuera del inventario. El validador de catálogos compara las claves únicas y avisa de duplicados en el catálogo base; los catálogos localizados no pueden declarar claves repetidas.

### Claves, cantidades plurales y placeholders

| Tipo | Clave | Cantidades | Placeholders por forma |
| --- | --- | --- | --- |
| plurals | `albums` | one, other | `one: implicit-1:d; other: implicit-1:d` |
| plurals | `bazarr_embedded_count` | one, other | `one: implicit-1:d; other: implicit-1:d` |
| plurals | `bazarr_files_count` | one, other | `one: implicit-1:d; other: implicit-1:d` |
| plurals | `bazarr_missing_count` | one, other | `one: implicit-1:d; other: implicit-1:d` |
| plurals | `bazarr_movie_missing_count` | one, other | `one: implicit-1:d; other: implicit-1:d` |
| plurals | `bazarr_movie_subtitles_count` | one, other | `one: implicit-1:d; other: implicit-1:d` |
| plurals | `bazarr_series_subtitle_count` | one, other | `one: 1:d, 2:d; other: 1:d, 2:d` |
| plurals | `books_count` | one, other | `one: implicit-1:d; other: implicit-1:d` |
| plurals | `clients_count` | one, other | `one: implicit-1:d; other: implicit-1:d` |
| plurals | `days_count` | one, other | `one: 1:d; other: 1:d` |
| plurals | `download_clients_count` | one, other | `one: implicit-1:d; other: implicit-1:d` |
| plurals | `episodes` | one, other | `one: implicit-1:d; other: implicit-1:d` |
| plurals | `plays_count` | one, other | `one: 1:d; other: 1:d` |
| plurals | `search_downloads` | one, other | `one: implicit-1:d; other: implicit-1:d` |
| plurals | `seasons` | one, other | `one: implicit-1:d; other: implicit-1:d` |
| plurals | `selected_count` | one, other | `one: implicit-1:d; other: implicit-1:d` |
| plurals | `servers_count` | one, other | `one: 1:d; other: 1:d` |
| plurals | `services_count` | one, other | `one: implicit-1:d; other: implicit-1:d` |
| plurals | `streams` | one, other | `one: implicit-1:d; other: implicit-1:d` |
| plurals | `tag_count` | one, other | `one: implicit-1:d; other: implicit-1:d` |
| plurals | `tracks` | one, other | `one: implicit-1:d; other: implicit-1:d` |
| plurals | `viewers_count` | one, other | `one: 1:d; other: 1:d` |
| string | `abandoned` | — | `sin placeholders` |
| string | `accounts` | — | `sin placeholders` |
| string | `acknowledged` | — | `sin placeholders` |
| string | `actions` | — | `sin placeholders` |
| string | `active` | — | `sin placeholders` |
| string | `active_downloads` | — | `sin placeholders` |
| string | `active_only` | — | `sin placeholders` |
| string | `active_peers` | — | `sin placeholders` |
| string | `active_streams` | — | `sin placeholders` |
| string | `active_streams` | — | `sin placeholders` |
| string | `active_users` | — | `sin placeholders` |
| string | `active_users` | — | `sin placeholders` |
| string | `activity` | — | `sin placeholders` |
| string | `activity_by_day_of_week` | — | `sin placeholders` |
| string | `activity_by_hour_of_day` | — | `sin placeholders` |
| string | `activity_cards` | — | `sin placeholders` |
| string | `activity_cards_description` | — | `sin placeholders` |
| string | `add` | — | `sin placeholders` |
| string | `add_audiobooks` | — | `sin placeholders` |
| string | `add_audiobooks_ebooks` | — | `sin placeholders` |
| string | `add_custom_webpage` | — | `sin placeholders` |
| string | `add_dashboard_cards` | — | `sin placeholders` |
| string | `add_download` | — | `sin placeholders` |
| string | `add_download_client` | — | `sin placeholders` |
| string | `add_ebooks` | — | `sin placeholders` |
| string | `add_exclusion` | — | `sin placeholders` |
| string | `add_exclusion_description` | — | `sin placeholders` |
| string | `add_header` | — | `sin placeholders` |
| string | `add_instance` | — | `sin placeholders` |
| string | `add_media_server` | — | `sin placeholders` |
| string | `add_tautulli` | — | `sin placeholders` |
| string | `add_to_arr` | — | `1:s` |
| string | `add_tracearr` | — | `sin placeholders` |
| string | `add_volume` | — | `sin placeholders` |
| string | `add_webpage` | — | `sin placeholders` |
| string | `add_wol_device` | — | `sin placeholders` |
| string | `added` | — | `sin placeholders` |
| string | `added_on` | — | `1:s` |
| string | `added_on_label` | — | `sin placeholders` |
| string | `additional_items_count` | — | `1:d` |
| string | `admin` | — | `sin placeholders` |
| string | `advanced` | — | `sin placeholders` |
| string | `age` | — | `sin placeholders` |
| string | `airing_next` | — | `1:s` |
| string | `airing_next_format` | — | `sin placeholders` |
| string | `album_import_incomplete` | — | `sin placeholders` |
| string | `albums_header` | — | `sin placeholders` |
| string | `alerts` | — | `sin placeholders` |
| string | `all` | — | `sin placeholders` |
| string | `all_albums` | — | `sin placeholders` |
| string | `all_books` | — | `sin placeholders` |
| string | `all_cards_added` | — | `sin placeholders` |
| string | `all_episodes` | — | `sin placeholders` |
| string | `all_genres` | — | `sin placeholders` |
| string | `all_languages` | — | `sin placeholders` |
| string | `all_libraries` | — | `sin placeholders` |
| string | `all_seasons` | — | `sin placeholders` |
| string | `all_time` | — | `sin placeholders` |
| string | `allow_self_signed_certs` | — | `sin placeholders` |
| string | `alltime_downloaded` | — | `sin placeholders` |
| string | `alltime_uploaded` | — | `sin placeholders` |
| string | `also_known_as` | — | `sin placeholders` |
| string | `always_ask` | — | `sin placeholders` |
| string | `amoled` | — | `sin placeholders` |
| string | `analytics` | — | `sin placeholders` |
| string | `anime` | — | `sin placeholders` |
| string | `announced` | — | `sin placeholders` |
| string | `any` | — | `sin placeholders` |
| string | `api_key` | — | `sin placeholders` |
| string | `api_key_in_browser` | — | `sin placeholders` |
| string | `api_key_placeholder` | — | `sin placeholders` |
| string | `app_data_path` | — | `sin placeholders` |
| string | `app_language` | — | `sin placeholders` |
| string | `app_language_english` | — | `sin placeholders` |
| string | `app_language_spanish_es` | — | `sin placeholders` |
| string | `app_language_system` | — | `sin placeholders` |
| string | `app_link` | — | `sin placeholders` |
| string | `app_name` | — | `sin placeholders` |
| string | `appearance` | — | `sin placeholders` |
| string | `appearances` | — | `sin placeholders` |
| string | `apply_globally` | — | `sin placeholders` |
| string | `apply_globally_message` | — | `sin placeholders` |
| string | `approve` | — | `sin placeholders` |
| string | `approve_request` | — | `sin placeholders` |
| string | `approved` | — | `sin placeholders` |
| string | `approved_by` | — | `sin placeholders` |
| string | `approved_requests` | — | `sin placeholders` |
| string | `are_you_sure` | — | `sin placeholders` |
| string | `are_you_sure` | — | `sin placeholders` |
| string | `arr_library_shortcut` | — | `1:s` |
| string | `arr_search_shortcut` | — | `1:s` |
| string | `arrmatey` | — | `sin placeholders` |
| string | `artist_monitoring` | — | `sin placeholders` |
| string | `at_least_one_section_visible` | — | `sin placeholders` |
| string | `audio` | — | `sin placeholders` |
| string | `audiobook` | — | `sin placeholders` |
| string | `audiobook_file_added` | — | `sin placeholders` |
| string | `audiobook_file_deleted` | — | `sin placeholders` |
| string | `audiobook_info_authors` | — | `sin placeholders` |
| string | `audiobook_info_narrators` | — | `sin placeholders` |
| string | `audiobook_metadata_profile` | — | `sin placeholders` |
| string | `audiobook_quality_profile` | — | `sin placeholders` |
| string | `audiobook_root_folder` | — | `sin placeholders` |
| string | `audiobooks` | — | `sin placeholders` |
| string | `audiobooks_not_configured` | — | `sin placeholders` |
| string | `audiobooks_not_configured_desc` | — | `sin placeholders` |
| string | `auth_type` | — | `sin placeholders` |
| string | `auth_type_api_key` | — | `sin placeholders` |
| string | `auth_type_jellyfin` | — | `sin placeholders` |
| string | `auth_type_local` | — | `sin placeholders` |
| string | `auth_type_plex` | — | `sin placeholders` |
| string | `auth_type_quick_connect` | — | `sin placeholders` |
| string | `authenticated_session` | — | `sin placeholders` |
| string | `authentication` | — | `sin placeholders` |
| string | `automatic` | — | `sin placeholders` |
| string | `automatic_search` | — | `sin placeholders` |
| string | `automatically_switch_release` | — | `sin placeholders` |
| string | `automatically_switch_releass_description` | — | `sin placeholders` |
| string | `availability` | — | `sin placeholders` |
| string | `available` | — | `sin placeholders` |
| string | `available_endpoints` | — | `sin placeholders` |
| string | `available_on_server` | — | `implicit-1:s` |
| string | `back` | — | `sin placeholders` |
| string | `backup` | — | `sin placeholders` |
| string | `backup_database` | — | `sin placeholders` |
| string | `backup_description` | — | `sin placeholders` |
| string | `backup_restore` | — | `sin placeholders` |
| string | `backup_restore_description` | — | `sin placeholders` |
| string | `bandwidth` | — | `sin placeholders` |
| string | `bandwidth_kbps` | — | `implicit-1:d` |
| string | `bandwidth_mbps` | — | `implicit-1:s` |
| string | `banner_blur` | — | `sin placeholders` |
| string | `banner_blur_high` | — | `sin placeholders` |
| string | `banner_blur_low` | — | `sin placeholders` |
| string | `banner_blur_normal` | — | `sin placeholders` |
| string | `banner_blur_off` | — | `sin placeholders` |
| string | `bazarr` | — | `sin placeholders` |
| string | `bazarr` | — | `sin placeholders` |
| string | `bazarr_auto_search` | — | `sin placeholders` |
| string | `bazarr_delete_subtitle` | — | `sin placeholders` |
| string | `bazarr_description` | — | `sin placeholders` |
| string | `bazarr_description` | — | `sin placeholders` |
| string | `bazarr_details_integration_description` | — | `sin placeholders` |
| string | `bazarr_details_integration_title` | — | `sin placeholders` |
| string | `bazarr_download_subtitle` | — | `sin placeholders` |
| string | `bazarr_missing_subtitles` | — | `sin placeholders` |
| string | `bazarr_movie_subtitle_summary` | — | `1:s, 2:s` |
| string | `bazarr_no_results` | — | `sin placeholders` |
| string | `bazarr_no_subtitles` | — | `sin placeholders` |
| string | `bazarr_no_wanted_episodes` | — | `sin placeholders` |
| string | `bazarr_no_wanted_movies` | — | `sin placeholders` |
| string | `bazarr_providers` | — | `sin placeholders` |
| string | `bazarr_reset_providers` | — | `sin placeholders` |
| string | `bazarr_search_subtitles` | — | `sin placeholders` |
| string | `bazarr_subtitles` | — | `sin placeholders` |
| string | `bazarr_wanted_episodes` | — | `sin placeholders` |
| string | `bazarr_wanted_movies` | — | `sin placeholders` |
| string | `bitrate` | — | `sin placeholders` |
| string | `blocklist` | — | `sin placeholders` |
| string | `blocklist_message` | — | `sin placeholders` |
| string | `blocklist_title` | — | `sin placeholders` |
| string | `bmac_link` | — | `sin placeholders` |
| string | `book_delete_message` | — | `sin placeholders` |
| string | `book_file_deleted` | — | `sin placeholders` |
| string | `book_file_imported` | — | `sin placeholders` |
| string | `book_file_renamed` | — | `sin placeholders` |
| string | `book_import_incomplete` | — | `sin placeholders` |
| string | `book_monitoring` | — | `sin placeholders` |
| string | `books` | — | `sin placeholders` |
| string | `books_area_books_tab` | — | `1:d` |
| string | `books_area_series_tab` | — | `1:d` |
| string | `bookshelf_description` | — | `sin placeholders` |
| string | `born_on` | — | `1:s, 2:s` |
| string | `both` | — | `sin placeholders` |
| string | `browse_folder` | — | `sin placeholders` |
| string | `browse_folder_title` | — | `sin placeholders` |
| string | `budget` | — | `sin placeholders` |
| string | `bug_report` | — | `sin placeholders` |
| string | `bug_report_link` | — | `sin placeholders` |
| string | `cache_on_disk` | — | `sin placeholders` |
| string | `cache_on_disk_description` | — | `sin placeholders` |
| string | `calendar` | — | `sin placeholders` |
| string | `calendar_cards` | — | `sin placeholders` |
| string | `calendar_cards_description` | — | `sin placeholders` |
| string | `calendar_focus_yesterday` | — | `sin placeholders` |
| string | `calendar_focus_yesterday_desc` | — | `sin placeholders` |
| string | `camera_permission_required` | — | `sin placeholders` |
| string | `cancel` | — | `sin placeholders` |
| string | `cancel_request` | — | `sin placeholders` |
| string | `cast` | — | `sin placeholders` |
| string | `category` | — | `sin placeholders` |
| string | `category_optional` | — | `sin placeholders` |
| string | `cert_ca_badge` | — | `sin placeholders` |
| string | `cert_chain_count` | — | `1:d` |
| string | `cert_common_name` | — | `sin placeholders` |
| string | `cert_details` | — | `sin placeholders` |
| string | `cert_domains_ips` | — | `sin placeholders` |
| string | `cert_invalid_format` | — | `sin placeholders` |
| string | `cert_issuer` | — | `sin placeholders` |
| string | `cert_valid_until` | — | `sin placeholders` |
| string | `changelog` | — | `sin placeholders` |
| string | `channels` | — | `sin placeholders` |
| string | `chaptarr` | — | `sin placeholders` |
| string | `chaptarr_description` | — | `sin placeholders` |
| string | `clear` | — | `sin placeholders` |
| string | `clear_all` | — | `sin placeholders` |
| string | `clear_data` | — | `sin placeholders` |
| string | `clear_data_confirm` | — | `sin placeholders` |
| string | `client` | — | `sin placeholders` |
| string | `client_api_key` | — | `sin placeholders` |
| string | `client_enabled` | — | `sin placeholders` |
| string | `client_label` | — | `sin placeholders` |
| string | `client_password` | — | `sin placeholders` |
| string | `client_remove_message` | — | `sin placeholders` |
| string | `client_remove_title` | — | `sin placeholders` |
| string | `client_type` | — | `sin placeholders` |
| string | `client_url` | — | `sin placeholders` |
| string | `client_username` | — | `sin placeholders` |
| string | `close` | — | `sin placeholders` |
| string | `closed` | — | `sin placeholders` |
| string | `codec` | — | `sin placeholders` |
| string | `collapse_all` | — | `sin placeholders` |
| string | `color` | — | `sin placeholders` |
| string | `color` | — | `sin placeholders` |
| string | `combine_seerr_arr_media_description` | — | `sin placeholders` |
| string | `combine_seerr_arr_media_title` | — | `sin placeholders` |
| string | `comics` | — | `sin placeholders` |
| string | `command_queued` | — | `sin placeholders` |
| string | `comment` | — | `sin placeholders` |
| string | `comments` | — | `sin placeholders` |
| string | `commit_tag` | — | `sin placeholders` |
| string | `completed` | — | `sin placeholders` |
| string | `completed_only` | — | `sin placeholders` |
| string | `concurrent_streams` | — | `sin placeholders` |
| string | `configure_audiobooks` | — | `sin placeholders` |
| string | `configure_ebooks` | — | `sin placeholders` |
| string | `configure_links` | — | `sin placeholders` |
| string | `configure_server` | — | `1:s` |
| string | `confirm` | — | `sin placeholders` |
| string | `confirm_close_issue` | — | `sin placeholders` |
| string | `confirm_delete` | — | `sin placeholders` |
| string | `confirm_delete_custom_webpage` | — | `sin placeholders` |
| string | `confirm_delete_download_client` | — | `1:s` |
| string | `confirm_delete_download_client` | — | `sin placeholders` |
| string | `confirm_delete_file` | — | `sin placeholders` |
| string | `confirm_delete_instance` | — | `1:s` |
| string | `confirm_delete_wol_device` | — | `sin placeholders` |
| string | `confirm_grab_release` | — | `1:s` |
| string | `conflict_on_fields` | — | `sin placeholders` |
| string | `connect` | — | `sin placeholders` |
| string | `connected` | — | `sin placeholders` |
| string | `connected_servers` | — | `sin placeholders` |
| string | `connected_to_ssid` | — | `implicit-1:s` |
| string | `connection_failed` | — | `sin placeholders` |
| string | `connection_status` | — | `sin placeholders` |
| string | `connection_success` | — | `sin placeholders` |
| string | `connections` | — | `sin placeholders` |
| string | `container` | — | `sin placeholders` |
| string | `continue_watching` | — | `sin placeholders` |
| string | `continuing` | — | `sin placeholders` |
| string | `continuing_only` | — | `sin placeholders` |
| string | `continuing_unknown` | — | `sin placeholders` |
| string | `copied_to_clipboard` | — | `sin placeholders` |
| string | `copy_link` | — | `sin placeholders` |
| string | `copy_sign_in_link` | — | `sin placeholders` |
| string | `couldnt_connect` | — | `sin placeholders` |
| string | `couldnt_connect_message` | — | `sin placeholders` |
| string | `cpu_cores` | — | `sin placeholders` |
| string | `crash_report_subject` | — | `sin placeholders` |
| string | `created_by` | — | `sin placeholders` |
| string | `crew` | — | `sin placeholders` |
| string | `current_network` | — | `implicit-1:s` |
| string | `custom_filters` | — | `sin placeholders` |
| string | `custom_format` | — | `sin placeholders` |
| string | `custom_headers` | — | `sin placeholders` |
| string | `custom_headers_description` | — | `sin placeholders` |
| string | `custom_page_description` | — | `sin placeholders` |
| string | `custom_page_placeholder` | — | `sin placeholders` |
| string | `custom_score` | — | `sin placeholders` |
| string | `custom_timeout_seconds` | — | `sin placeholders` |
| string | `custom_webpage` | — | `sin placeholders` |
| string | `custom_webpages` | — | `sin placeholders` |
| string | `customization_options` | — | `sin placeholders` |
| string | `customize_navigation` | — | `sin placeholders` |
| string | `customize_navigation_description` | — | `sin placeholders` |
| string | `customize_shortcuts` | — | `sin placeholders` |
| string | `customize_shortcuts_description` | — | `sin placeholders` |
| string | `cutoff_unmet` | — | `sin placeholders` |
| string | `daily` | — | `sin placeholders` |
| string | `dark` | — | `sin placeholders` |
| string | `dashboard` | — | `sin placeholders` |
| string | `dashboard_activity_queue_overview` | — | `sin placeholders` |
| string | `dashboard_arr_overview` | — | `sin placeholders` |
| string | `dashboard_bazarr_overview` | — | `sin placeholders` |
| string | `dashboard_discover_feed` | — | `sin placeholders` |
| string | `dashboard_discover_quick_pick` | — | `sin placeholders` |
| string | `dashboard_discover_spotlight` | — | `sin placeholders` |
| string | `dashboard_download_clients_overview` | — | `sin placeholders` |
| string | `dashboard_first_launch` | — | `sin placeholders` |
| string | `dashboard_instance_dashboards` | — | `sin placeholders` |
| string | `dashboard_network_monitor` | — | `sin placeholders` |
| string | `dashboard_pending_issues` | — | `sin placeholders` |
| string | `dashboard_pending_requests` | — | `sin placeholders` |
| string | `dashboard_playback_overview` | — | `sin placeholders` |
| string | `dashboard_prowlarr_overview` | — | `sin placeholders` |
| string | `dashboard_recently_added` | — | `sin placeholders` |
| string | `dashboard_seerr_overview` | — | `sin placeholders` |
| string | `dashboard_todays_releases` | — | `sin placeholders` |
| string | `dashboard_tracearr_active_streams` | — | `sin placeholders` |
| string | `dashboard_tracearr_overview` | — | `sin placeholders` |
| string | `dashboard_upcoming_releases` | — | `sin placeholders` |
| string | `decision` | — | `sin placeholders` |
| string | `decline` | — | `sin placeholders` |
| string | `decline_request` | — | `sin placeholders` |
| string | `declined` | — | `sin placeholders` |
| string | `deep_links` | — | `sin placeholders` |
| string | `deep_links_description` | — | `sin placeholders` |
| string | `deep_links_title` | — | `sin placeholders` |
| string | `default_label` | — | `sin placeholders` |
| string | `delete` | — | `sin placeholders` |
| string | `delete_album` | — | `sin placeholders` |
| string | `delete_album_confirm` | — | `1:s` |
| string | `delete_files` | — | `sin placeholders` |
| string | `delete_files_description` | — | `sin placeholders` |
| string | `delete_request` | — | `sin placeholders` |
| string | `delete_season` | — | `1:d` |
| string | `delete_season_confirm` | — | `1:d` |
| string | `deleted` | — | `sin placeholders` |
| string | `deleted` | — | `sin placeholders` |
| string | `deluge_description` | — | `sin placeholders` |
| string | `description` | — | `sin placeholders` |
| string | `deselect_all` | — | `sin placeholders` |
| string | `destination` | — | `sin placeholders` |
| string | `details` | — | `sin placeholders` |
| string | `dev_settings_launch_onboarding` | — | `sin placeholders` |
| string | `developer_settings` | — | `sin placeholders` |
| string | `device` | — | `sin placeholders` |
| string | `device_id` | — | `sin placeholders` |
| string | `dht_nodes` | — | `sin placeholders` |
| string | `digital_release` | — | `sin placeholders` |
| string | `digital_release_on` | — | `1:s` |
| string | `direct` | — | `sin placeholders` |
| string | `direct_http` | — | `sin placeholders` |
| string | `direct_play` | — | `sin placeholders` |
| string | `direct_stream` | — | `sin placeholders` |
| string | `direction` | — | `sin placeholders` |
| string | `disabled` | — | `sin placeholders` |
| string | `disabled_until` | — | `sin placeholders` |
| string | `discography_pack` | — | `sin placeholders` |
| string | `disconnect` | — | `sin placeholders` |
| string | `disconnect_media_server` | — | `1:s` |
| string | `disconnect_media_server_confirm` | — | `1:s` |
| string | `discover` | — | `sin placeholders` |
| string | `discover_sections` | — | `sin placeholders` |
| string | `discovered_plex_servers` | — | `sin placeholders` |
| string | `disk_almost_full` | — | `1:s, 2:d, implicit-1:f` |
| string | `disk_space` | — | `sin placeholders` |
| string | `dismiss` | — | `sin placeholders` |
| string | `dismiss_request` | — | `sin placeholders` |
| string | `docker` | — | `sin placeholders` |
| string | `docker_bridge_unroutable` | — | `sin placeholders` |
| string | `donate` | — | `sin placeholders` |
| string | `done` | — | `sin placeholders` |
| string | `download_card_compact` | — | `sin placeholders` |
| string | `download_card_detailed_grid` | — | `sin placeholders` |
| string | `download_card_standard` | — | `sin placeholders` |
| string | `download_card_table` | — | `sin placeholders` |
| string | `download_client` | — | `sin placeholders` |
| string | `download_client_authentication` | — | `sin placeholders` |
| string | `download_clients` | — | `sin placeholders` |
| string | `download_complete` | — | `sin placeholders` |
| string | `download_directory` | — | `sin placeholders` |
| string | `download_failed` | — | `sin placeholders` |
| string | `download_folder_imported` | — | `sin placeholders` |
| string | `download_ignored` | — | `sin placeholders` |
| string | `download_imported` | — | `sin placeholders` |
| string | `download_item_no_longer_available` | — | `sin placeholders` |
| string | `download_queue_error` | — | `sin placeholders` |
| string | `download_queue_success` | — | `sin placeholders` |
| string | `download_speed` | — | `sin placeholders` |
| string | `downloaded` | — | `sin placeholders` |
| string | `downloading` | — | `sin placeholders` |
| string | `downloading_file` | — | `1:s` |
| string | `downloading_progress` | — | `sin placeholders` |
| string | `downloads` | — | `sin placeholders` |
| string | `downloads_count` | — | `1:d` |
| string | `dual_panel_support_description` | — | `sin placeholders` |
| string | `dual_panel_support_title` | — | `sin placeholders` |
| string | `duration_minutes` | — | `1:d` |
| string | `duration_seconds` | — | `1:d` |
| string | `dynamic` | — | `sin placeholders` |
| string | `ebook` | — | `sin placeholders` |
| string | `ebook_metadata_profile` | — | `sin placeholders` |
| string | `ebook_quality_profile` | — | `sin placeholders` |
| string | `ebook_root_folder` | — | `sin placeholders` |
| string | `ebooks` | — | `sin placeholders` |
| string | `ebooks_not_configured` | — | `sin placeholders` |
| string | `ebooks_not_configured_desc` | — | `sin placeholders` |
| string | `edit` | — | `sin placeholders` |
| string | `edit_download_client` | — | `sin placeholders` |
| string | `edit_instance` | — | `sin placeholders` |
| string | `edit_navigation_drawer` | — | `sin placeholders` |
| string | `edit_path` | — | `sin placeholders` |
| string | `edit_webpage` | — | `sin placeholders` |
| string | `edit_wol_device` | — | `sin placeholders` |
| string | `email` | — | `sin placeholders` |
| string | `emby` | — | `sin placeholders` |
| string | `empty_dashboard_message` | — | `sin placeholders` |
| string | `empty_library` | — | `sin placeholders` |
| string | `empty_library_message` | — | `sin placeholders` |
| string | `enable_activity_polling` | — | `sin placeholders` |
| string | `enable_notifications` | — | `sin placeholders` |
| string | `enable_notifications_description` | — | `sin placeholders` |
| string | `enabled` | — | `sin placeholders` |
| string | `ended` | — | `sin placeholders` |
| string | `ended_only` | — | `sin placeholders` |
| string | `episode` | — | `sin placeholders` |
| string | `episode` | — | `sin placeholders` |
| string | `episode_delete_message` | — | `sin placeholders` |
| string | `episode_file_deleted` | — | `sin placeholders` |
| string | `episode_file_renamed` | — | `sin placeholders` |
| string | `episodes` | — | `sin placeholders` |
| string | `episodes_label_short` | — | `sin placeholders` |
| string | `error` | — | `sin placeholders` |
| string | `error` | — | `sin placeholders` |
| string | `error_adding_item` | — | `sin placeholders` |
| string | `error_deleting_item` | — | `sin placeholders` |
| string | `error_editing_item` | — | `sin placeholders` |
| string | `error_enter_folder_path` | — | `sin placeholders` |
| string | `error_generic_title` | — | `sin placeholders` |
| string | `error_get_manual_import_files` | — | `sin placeholders` |
| string | `error_network_title` | — | `sin placeholders` |
| string | `error_timeout_configure_instance` | — | `sin placeholders` |
| string | `error_timeout_description` | — | `sin placeholders` |
| string | `error_timeout_tip` | — | `1:s` |
| string | `error_timeout_title` | — | `sin placeholders` |
| string | `eta` | — | `sin placeholders` |
| string | `eta_ratio` | — | `sin placeholders` |
| string | `exclude` | — | `sin placeholders` |
| string | `existing` | — | `sin placeholders` |
| string | `existing_albums` | — | `sin placeholders` |
| string | `existing_books` | — | `sin placeholders` |
| string | `expand_all` | — | `sin placeholders` |
| string | `export_data` | — | `sin placeholders` |
| string | `export_password_prompt` | — | `sin placeholders` |
| string | `export_ready` | — | `sin placeholders` |
| string | `failed` | — | `sin placeholders` |
| string | `failed_to_delete` | — | `sin placeholders` |
| string | `failed_to_load_directory` | — | `sin placeholders` |
| string | `failing_indexers` | — | `sin placeholders` |
| string | `failing_indexers` | — | `sin placeholders` |
| string | `failure` | — | `sin placeholders` |
| string | `feature_request` | — | `sin placeholders` |
| string | `feature_request_link` | — | `sin placeholders` |
| string | `field_conflict` | — | `1:s` |
| string | `file_size` | — | `sin placeholders` |
| string | `files` | — | `sin placeholders` |
| string | `filter` | — | `sin placeholders` |
| string | `filter_and_sort` | — | `sin placeholders` |
| string | `filter_by` | — | `sin placeholders` |
| string | `filter_by_state` | — | `sin placeholders` |
| string | `filter_existing_files` | — | `sin placeholders` |
| string | `filter_existing_files_description` | — | `sin placeholders` |
| string | `filters` | — | `sin placeholders` |
| string | `finales_only` | — | `sin placeholders` |
| string | `first_album` | — | `sin placeholders` |
| string | `first_book` | — | `sin placeholders` |
| string | `first_season` | — | `sin placeholders` |
| string | `floating_navigation_bar_toggle_description` | — | `sin placeholders` |
| string | `floating_navigation_bar_toggle_title` | — | `sin placeholders` |
| string | `folder_label` | — | `1:s` |
| string | `folder_path` | — | `sin placeholders` |
| string | `folder_path_placeholder` | — | `sin placeholders` |
| string | `force_start` | — | `sin placeholders` |
| string | `forward` | — | `sin placeholders` |
| string | `framerate` | — | `sin placeholders` |
| string | `free_space` | — | `sin placeholders` |
| string | `free_space_lowercase` | — | `sin placeholders` |
| string | `fri` | — | `sin placeholders` |
| string | `future` | — | `sin placeholders` |
| string | `future_albums` | — | `sin placeholders` |
| string | `future_books` | — | `sin placeholders` |
| string | `generate` | — | `sin placeholders` |
| string | `generate_qr_code` | — | `sin placeholders` |
| string | `generate_qr_code_description` | — | `sin placeholders` |
| string | `genres` | — | `sin placeholders` |
| string | `github` | — | `sin placeholders` |
| string | `grab` | — | `sin placeholders` |
| string | `grab_release_message` | — | `sin placeholders` |
| string | `grab_release_title` | — | `sin placeholders` |
| string | `grabbed` | — | `sin placeholders` |
| string | `grant_camera_permission` | — | `sin placeholders` |
| string | `grid_density` | — | `sin placeholders` |
| string | `grid_density_compact` | — | `sin placeholders` |
| string | `grid_density_large` | — | `sin placeholders` |
| string | `grid_density_normal` | — | `sin placeholders` |
| string | `grid_density_small` | — | `sin placeholders` |
| string | `grid_density_xlarge` | — | `sin placeholders` |
| string | `grid_spacing` | — | `sin placeholders` |
| string | `grid_spacing_large` | — | `sin placeholders` |
| string | `grid_spacing_medium` | — | `sin placeholders` |
| string | `grid_spacing_none` | — | `sin placeholders` |
| string | `grid_spacing_small` | — | `sin placeholders` |
| string | `grid_view` | — | `sin placeholders` |
| string | `group_by` | — | `sin placeholders` |
| string | `group_none` | — | `sin placeholders` |
| string | `group_session_activity` | — | `sin placeholders` |
| string | `hash_v1` | — | `sin placeholders` |
| string | `hash_v2` | — | `sin placeholders` |
| string | `hdr` | — | `sin placeholders` |
| string | `header_name` | — | `sin placeholders` |
| string | `header_value` | — | `sin placeholders` |
| string | `health` | — | `sin placeholders` |
| string | `healthy_indexers` | — | `sin placeholders` |
| string | `healthy_indexers` | — | `sin placeholders` |
| string | `hidden_item` | — | `sin placeholders` |
| string | `hide_floating_navigation_bar_labels_description` | — | `sin placeholders` |
| string | `hide_floating_navigation_bar_labels_title` | — | `sin placeholders` |
| string | `hide_in_library_content` | — | `sin placeholders` |
| string | `hide_in_library_content_description` | — | `sin placeholders` |
| string | `history` | — | `sin placeholders` |
| string | `history_state_deleted` | — | `sin placeholders` |
| string | `history_state_failed` | — | `sin placeholders` |
| string | `history_state_ignored` | — | `sin placeholders` |
| string | `history_state_imported` | — | `sin placeholders` |
| string | `history_state_renamed` | — | `sin placeholders` |
| string | `home` | — | `sin placeholders` |
| string | `host` | — | `sin placeholders` |
| string | `host_description` | — | `1:s, 2:d` |
| string | `host_endpoint` | — | `sin placeholders` |
| string | `host_os` | — | `sin placeholders` |
| string | `host_placeholder` | — | `1:d` |
| string | `host_platform` | — | `sin placeholders` |
| string | `hour_ago` | — | `sin placeholders` |
| string | `hours_ago` | — | `1:d` |
| string | `http_logging_level` | — | `sin placeholders` |
| string | `http_sources` | — | `sin placeholders` |
| string | `import_action` | — | `sin placeholders` |
| string | `import_certificate_file` | — | `sin placeholders` |
| string | `import_complete` | — | `sin placeholders` |
| string | `import_data` | — | `sin placeholders` |
| string | `import_mode` | — | `sin placeholders` |
| string | `import_mode_copy` | — | `sin placeholders` |
| string | `import_mode_move` | — | `sin placeholders` |
| string | `import_password_prompt` | — | `sin placeholders` |
| string | `import_queued` | — | `sin placeholders` |
| string | `import_selected` | — | `sin placeholders` |
| string | `in_cinemas` | — | `sin placeholders` |
| string | `in_cinemas_on` | — | `1:s` |
| string | `in_library` | — | `sin placeholders` |
| string | `inactive` | — | `sin placeholders` |
| string | `include_overview` | — | `sin placeholders` |
| string | `include_preferences` | — | `sin placeholders` |
| string | `indexer` | — | `sin placeholders` |
| string | `indexer_health` | — | `sin placeholders` |
| string | `indexers` | — | `sin placeholders` |
| string | `indexers` | — | `sin placeholders` |
| string | `information` | — | `sin placeholders` |
| string | `information` | — | `sin placeholders` |
| string | `initial_failure` | — | `sin placeholders` |
| string | `install_type` | — | `sin placeholders` |
| string | `instance_connect_error` | — | `1:s` |
| string | `instance_connect_error_ios` | — | `sin placeholders` |
| string | `instance_label_exists` | — | `sin placeholders` |
| string | `instance_new_release` | — | `1:s` |
| string | `instance_notification_channel` | — | `1:s` |
| string | `instance_switcher_toggle_description` | — | `sin placeholders` |
| string | `instance_switcher_toggle_title` | — | `sin placeholders` |
| string | `instance_type` | — | `sin placeholders` |
| string | `instance_url_exists` | — | `sin placeholders` |
| string | `instances` | — | `sin placeholders` |
| string | `instances_overview` | — | `sin placeholders` |
| string | `integrations` | — | `sin placeholders` |
| string | `integrations_description` | — | `sin placeholders` |
| string | `interactive` | — | `sin placeholders` |
| string | `interactive_import` | — | `sin placeholders` |
| string | `interactive_import_scanned_description` | — | `1:d` |
| string | `interactive_search` | — | `sin placeholders` |
| string | `invalid_backup_file` | — | `sin placeholders` |
| string | `invalid_cert_file_type` | — | `sin placeholders` |
| string | `invalid_host` | — | `sin placeholders` |
| string | `invalid_url` | — | `sin placeholders` |
| string | `ip_address` | — | `sin placeholders` |
| string | `ip_address` | — | `sin placeholders` |
| string | `is_private` | — | `sin placeholders` |
| string | `issue_closed` | — | `sin placeholders` |
| string | `issues` | — | `sin placeholders` |
| string | `item_added_successfully` | — | `sin placeholders` |
| string | `item_deleted_successfully` | — | `sin placeholders` |
| string | `item_edited_successfully` | — | `sin placeholders` |
| string | `item_updated_successfully` | — | `sin placeholders` |
| string | `jellyfin` | — | `sin placeholders` |
| string | `jellyfin_emby_url_placeholder` | — | `sin placeholders` |
| string | `joined` | — | `sin placeholders` |
| string | `just_now` | — | `sin placeholders` |
| string | `kapowarr` | — | `sin placeholders` |
| string | `kapowarr_description` | — | `sin placeholders` |
| string | `keywords` | — | `sin placeholders` |
| string | `known_for` | — | `1:s` |
| string | `label` | — | `sin placeholders` |
| string | `label_player_device` | — | `sin placeholders` |
| string | `lan` | — | `sin placeholders` |
| string | `lan_bandwidth` | — | `sin placeholders` |
| string | `language` | — | `sin placeholders` |
| string | `languages` | — | `sin placeholders` |
| string | `large_screen_settings_title` | — | `sin placeholders` |
| string | `last_30_days` | — | `sin placeholders` |
| string | `last_7_days` | — | `sin placeholders` |
| string | `last_activity` | — | `sin placeholders` |
| string | `last_activity` | — | `sin placeholders` |
| string | `last_season` | — | `sin placeholders` |
| string | `last_seen_complete` | — | `sin placeholders` |
| string | `last_watched` | — | `1:s` |
| string | `latest_album` | — | `sin placeholders` |
| string | `latest_book` | — | `sin placeholders` |
| string | `latest_seasons` | — | `sin placeholders` |
| string | `layout_mode` | — | `sin placeholders` |
| string | `leeches` | — | `sin placeholders` |
| string | `libraries` | — | `sin placeholders` |
| string | `library` | — | `sin placeholders` |
| string | `library_view_customization` | — | `sin placeholders` |
| string | `library_view_customization_description` | — | `sin placeholders` |
| string | `lidarr_description` | — | `sin placeholders` |
| string | `light` | — | `sin placeholders` |
| string | `links_not_verified` | — | `sin placeholders` |
| string | `links_verified` | — | `sin placeholders` |
| string | `linux` | — | `sin placeholders` |
| string | `list_view` | — | `sin placeholders` |
| string | `listen_port` | — | `sin placeholders` |
| string | `listenarr_description` | — | `sin placeholders` |
| string | `load_more_history` | — | `sin placeholders` |
| string | `loading_indexers` | — | `sin placeholders` |
| string | `local_network` | — | `sin placeholders` |
| string | `local_network_denied_description` | — | `sin placeholders` |
| string | `local_network_denied_title` | — | `sin placeholders` |
| string | `local_network_description` | — | `sin placeholders` |
| string | `local_network_endpoint` | — | `sin placeholders` |
| string | `local_network_rationale_description` | — | `sin placeholders` |
| string | `local_network_rationale_title` | — | `sin placeholders` |
| string | `local_network_switching` | — | `sin placeholders` |
| string | `local_network_url` | — | `sin placeholders` |
| string | `local_only` | — | `sin placeholders` |
| string | `location` | — | `sin placeholders` |
| string | `location_denied` | — | `sin placeholders` |
| string | `location_denied_message` | — | `sin placeholders` |
| string | `location_rationale_description_android` | — | `sin placeholders` |
| string | `location_rationale_description_ios` | — | `sin placeholders` |
| string | `location_rationale_title` | — | `sin placeholders` |
| string | `mac_address` | — | `sin placeholders` |
| string | `macos` | — | `sin placeholders` |
| string | `magnet_or_url` | — | `sin placeholders` |
| string | `manage` | — | `sin placeholders` |
| string | `manual_import` | — | `sin placeholders` |
| string | `manual_import_directory_description` | — | `sin placeholders` |
| string | `manual_import_failed` | — | `sin placeholders` |
| string | `manual_token` | — | `sin placeholders` |
| string | `mark_all_seasons_as_available` | — | `sin placeholders` |
| string | `mark_as_available` | — | `sin placeholders` |
| string | `media` | — | `sin placeholders` |
| string | `media_files` | — | `sin placeholders` |
| string | `media_length` | — | `sin placeholders` |
| string | `media_library` | — | `sin placeholders` |
| string | `media_not_found_in_cache` | — | `sin placeholders` |
| string | `media_server` | — | `sin placeholders` |
| string | `media_servers` | — | `sin placeholders` |
| string | `media_servers_description` | — | `sin placeholders` |
| string | `mediums_short` | — | `sin placeholders` |
| string | `message` | — | `sin placeholders` |
| string | `message_optional` | — | `sin placeholders` |
| string | `metadata_profile` | — | `sin placeholders` |
| string | `midseason_finale` | — | `sin placeholders` |
| string | `minimum_availability` | — | `sin placeholders` |
| string | `minute_ago` | — | `sin placeholders` |
| string | `minutes_ago` | — | `1:d` |
| string | `missing` | — | `sin placeholders` |
| string | `missing_albums` | — | `sin placeholders` |
| string | `missing_books` | — | `sin placeholders` |
| string | `modified_by` | — | `sin placeholders` |
| string | `mon` | — | `sin placeholders` |
| string | `monitor` | — | `sin placeholders` |
| string | `monitor_author` | — | `sin placeholders` |
| string | `monitor_authors_audiobooks` | — | `sin placeholders` |
| string | `monitor_authors_ebooks` | — | `sin placeholders` |
| string | `monitor_new_albums` | — | `sin placeholders` |
| string | `monitor_new_audiobooks` | — | `sin placeholders` |
| string | `monitor_new_books` | — | `sin placeholders` |
| string | `monitor_new_ebooks` | — | `sin placeholders` |
| string | `monitor_new_issues` | — | `sin placeholders` |
| string | `monitor_new_issues_desc` | — | `sin placeholders` |
| string | `monitor_new_seasons` | — | `sin placeholders` |
| string | `monitor_specials` | — | `sin placeholders` |
| string | `monitor_volume` | — | `sin placeholders` |
| string | `monitored` | — | `sin placeholders` |
| string | `monitoring` | — | `sin placeholders` |
| string | `monitoring_scheme` | — | `sin placeholders` |
| string | `monitoring_scheme_all` | — | `sin placeholders` |
| string | `monitoring_scheme_desc` | — | `sin placeholders` |
| string | `monitoring_scheme_edit_desc` | — | `sin placeholders` |
| string | `monitoring_scheme_missing` | — | `sin placeholders` |
| string | `monitoring_scheme_none` | — | `sin placeholders` |
| string | `monitoring_updated_successfully` | — | `sin placeholders` |
| string | `month` | — | `sin placeholders` |
| string | `more_options` | — | `sin placeholders` |
| string | `most_recent_failure` | — | `sin placeholders` |
| string | `move_files` | — | `sin placeholders` |
| string | `move_files` | — | `sin placeholders` |
| string | `move_files_confirm` | — | `1:s` |
| string | `move_files_description` | — | `sin placeholders` |
| string | `movie` | — | `sin placeholders` |
| string | `movie_file_deleted` | — | `sin placeholders` |
| string | `movie_file_imported` | — | `sin placeholders` |
| string | `movie_file_renamed` | — | `sin placeholders` |
| string | `movie_folder_imported` | — | `sin placeholders` |
| string | `movie_singular` | — | `sin placeholders` |
| string | `movies` | — | `sin placeholders` |
| string | `music` | — | `sin placeholders` |
| string | `name` | — | `sin placeholders` |
| string | `narrated_by` | — | `1:s` |
| string | `narrated_by` | — | `1:s` |
| string | `navigation` | — | `sin placeholders` |
| string | `navigation_bar_configuration` | — | `sin placeholders` |
| string | `navigation_items_drawer` | — | `sin placeholders` |
| string | `navigation_items_hidden` | — | `sin placeholders` |
| string | `navigation_items_selected` | — | `sin placeholders` |
| string | `navigation_items_visible` | — | `sin placeholders` |
| string | `network` | — | `sin placeholders` |
| string | `network_security` | — | `sin placeholders` |
| string | `network_security_description` | — | `sin placeholders` |
| string | `network_status` | — | `sin placeholders` |
| string | `new_album` | — | `sin placeholders` |
| string | `new_albums` | — | `sin placeholders` |
| string | `new_book` | — | `sin placeholders` |
| string | `new_books` | — | `sin placeholders` |
| string | `new_episode` | — | `sin placeholders` |
| string | `new_release` | — | `sin placeholders` |
| string | `new_seasons` | — | `sin placeholders` |
| string | `new_version_available` | — | `1:s` |
| string | `next_airing` | — | `sin placeholders` |
| string | `next_album` | — | `sin placeholders` |
| string | `next_book` | — | `sin placeholders` |
| string | `next_month` | — | `sin placeholders` |
| string | `no` | — | `sin placeholders` |
| string | `no` | — | `sin placeholders` |
| string | `no_active_peers` | — | `sin placeholders` |
| string | `no_active_streams` | — | `sin placeholders` |
| string | `no_activity` | — | `sin placeholders` |
| string | `no_activity` | — | `sin placeholders` |
| string | `no_api_key` | — | `sin placeholders` |
| string | `no_app_found` | — | `sin placeholders` |
| string | `no_audiobook_root_folder_configured` | — | `sin placeholders` |
| string | `no_audiobook_root_folder_selected` | — | `sin placeholders` |
| string | `no_auth_required` | — | `sin placeholders` |
| string | `no_blocklist` | — | `sin placeholders` |
| string | `no_change` | — | `sin placeholders` |
| string | `no_download_clients` | — | `sin placeholders` |
| string | `no_downloaded_media` | — | `sin placeholders` |
| string | `no_ebook_root_folder_configured` | — | `sin placeholders` |
| string | `no_ebook_root_folder_selected` | — | `sin placeholders` |
| string | `no_episodes_found_for_series` | — | `sin placeholders` |
| string | `no_files` | — | `sin placeholders` |
| string | `no_history` | — | `sin placeholders` |
| string | `no_history` | — | `sin placeholders` |
| string | `no_importable_files_found` | — | `sin placeholders` |
| string | `no_importable_files_found_directory` | — | `sin placeholders` |
| string | `no_indexers_configured` | — | `sin placeholders` |
| string | `no_issues` | — | `sin placeholders` |
| string | `no_issues_found` | — | `sin placeholders` |
| string | `no_items_available_for_action` | — | `sin placeholders` |
| string | `no_media_found` | — | `sin placeholders` |
| string | `no_media_info` | — | `sin placeholders` |
| string | `no_media_servers_configured` | — | `sin placeholders` |
| string | `no_media_servers_description` | — | `sin placeholders` |
| string | `no_network` | — | `sin placeholders` |
| string | `no_pending_issues` | — | `sin placeholders` |
| string | `no_pending_requests` | — | `sin placeholders` |
| string | `no_query_results` | — | `1:s` |
| string | `no_query_results_label` | — | `sin placeholders` |
| string | `no_query_results_link` | — | `1:s` |
| string | `no_requests_found` | — | `sin placeholders` |
| string | `no_results_found` | — | `sin placeholders` |
| string | `no_stats_available` | — | `sin placeholders` |
| string | `no_stream_history` | — | `sin placeholders` |
| string | `no_tracker` | — | `sin placeholders` |
| string | `no_trackers` | — | `sin placeholders` |
| string | `no_type_instances` | — | `1:s` |
| string | `no_type_instances_message` | — | `1:s` |
| string | `no_violations_found` | — | `sin placeholders` |
| string | `no_wanted_items` | — | `sin placeholders` |
| string | `none` | — | `sin placeholders` |
| string | `none` | — | `sin placeholders` |
| string | `not_a_sonarr_instance` | — | `sin placeholders` |
| string | `not_added` | — | `sin placeholders` |
| string | `not_configured` | — | `sin placeholders` |
| string | `not_requested` | — | `sin placeholders` |
| string | `not_tested` | — | `sin placeholders` |
| string | `nothing_on_today` | — | `sin placeholders` |
| string | `nothing_recently_added` | — | `sin placeholders` |
| string | `nothing_to_continue_watching` | — | `sin placeholders` |
| string | `nothing_upcoming` | — | `sin placeholders` |
| string | `now_playing` | — | `sin placeholders` |
| string | `nzbget_description` | — | `sin placeholders` |
| string | `offline` | — | `sin placeholders` |
| string | `ok` | — | `sin placeholders` |
| string | `onboarding` | — | `sin placeholders` |
| string | `onboarding_add_instance` | — | `sin placeholders` |
| string | `onboarding_back` | — | `sin placeholders` |
| string | `onboarding_choice_backup_desc` | — | `sin placeholders` |
| string | `onboarding_choice_backup_title` | — | `sin placeholders` |
| string | `onboarding_choice_fresh_desc` | — | `sin placeholders` |
| string | `onboarding_choice_fresh_title` | — | `sin placeholders` |
| string | `onboarding_choice_skip_desc` | — | `sin placeholders` |
| string | `onboarding_choice_skip_title` | — | `sin placeholders` |
| string | `onboarding_connected_format` | — | `1:s` |
| string | `onboarding_continue` | — | `sin placeholders` |
| string | `onboarding_feature_activity_desc` | — | `sin placeholders` |
| string | `onboarding_feature_activity_title` | — | `sin placeholders` |
| string | `onboarding_feature_backup_sync_desc` | — | `sin placeholders` |
| string | `onboarding_feature_backup_sync_title` | — | `sin placeholders` |
| string | `onboarding_feature_calendar_desc` | — | `sin placeholders` |
| string | `onboarding_feature_calendar_title` | — | `sin placeholders` |
| string | `onboarding_feature_cross_service_desc` | — | `sin placeholders` |
| string | `onboarding_feature_cross_service_title` | — | `sin placeholders` |
| string | `onboarding_feature_local_network_desc` | — | `sin placeholders` |
| string | `onboarding_feature_local_network_title` | — | `sin placeholders` |
| string | `onboarding_feature_multi_instance_desc` | — | `sin placeholders` |
| string | `onboarding_feature_multi_instance_title` | — | `sin placeholders` |
| string | `onboarding_feature_search_indexers_desc` | — | `sin placeholders` |
| string | `onboarding_feature_search_indexers_title` | — | `sin placeholders` |
| string | `onboarding_feature_unified_library_desc` | — | `sin placeholders` |
| string | `onboarding_feature_unified_library_title` | — | `sin placeholders` |
| string | `onboarding_features_media_subtitle` | — | `sin placeholders` |
| string | `onboarding_features_media_title` | — | `sin placeholders` |
| string | `onboarding_features_power_subtitle` | — | `sin placeholders` |
| string | `onboarding_features_power_title` | — | `sin placeholders` |
| string | `onboarding_features_subtitle` | — | `sin placeholders` |
| string | `onboarding_features_title` | — | `sin placeholders` |
| string | `onboarding_get_started` | — | `sin placeholders` |
| string | `onboarding_instances_empty` | — | `sin placeholders` |
| string | `onboarding_instances_subtitle` | — | `sin placeholders` |
| string | `onboarding_instances_title` | — | `sin placeholders` |
| string | `onboarding_next` | — | `sin placeholders` |
| string | `onboarding_notifications_enable_button` | — | `sin placeholders` |
| string | `onboarding_notifications_enabled` | — | `sin placeholders` |
| string | `onboarding_pref_dynamic_color` | — | `sin placeholders` |
| string | `onboarding_pref_dynamic_color_desc` | — | `sin placeholders` |
| string | `onboarding_pref_nav_logos` | — | `sin placeholders` |
| string | `onboarding_pref_nav_logos_desc` | — | `sin placeholders` |
| string | `onboarding_pref_nav_reorder_button` | — | `sin placeholders` |
| string | `onboarding_pref_nav_reorder_desc` | — | `sin placeholders` |
| string | `onboarding_pref_nav_reorder_title` | — | `sin placeholders` |
| string | `onboarding_pref_nav_style_floating` | — | `sin placeholders` |
| string | `onboarding_pref_nav_style_standard` | — | `sin placeholders` |
| string | `onboarding_pref_nav_tabs_desc` | — | `sin placeholders` |
| string | `onboarding_pref_nav_tabs_title` | — | `sin placeholders` |
| string | `onboarding_pref_notifications_desc` | — | `sin placeholders` |
| string | `onboarding_pref_notifications_title` | — | `sin placeholders` |
| string | `onboarding_pref_polling` | — | `sin placeholders` |
| string | `onboarding_pref_polling_desc` | — | `sin placeholders` |
| string | `onboarding_pref_theme` | — | `sin placeholders` |
| string | `onboarding_preferences_subtitle` | — | `sin placeholders` |
| string | `onboarding_preferences_title` | — | `sin placeholders` |
| string | `onboarding_ready_explore` | — | `sin placeholders` |
| string | `onboarding_ready_subtitle` | — | `sin placeholders` |
| string | `onboarding_ready_title` | — | `sin placeholders` |
| string | `onboarding_services_and_clients_connected` | — | `1:s, 2:s` |
| string | `onboarding_set_sail` | — | `sin placeholders` |
| string | `onboarding_setup_choice_subtitle` | — | `sin placeholders` |
| string | `onboarding_setup_choice_title` | — | `sin placeholders` |
| string | `onboarding_skip` | — | `sin placeholders` |
| string | `onboarding_supported_services` | — | `sin placeholders` |
| string | `onboarding_welcome_subtitle` | — | `sin placeholders` |
| string | `onboarding_welcome_title` | — | `sin placeholders` |
| string | `online` | — | `sin placeholders` |
| string | `open` | — | `sin placeholders` |
| string | `open_in_browser` | — | `sin placeholders` |
| string | `open_issues` | — | `sin placeholders` |
| string | `open_location_permissions` | — | `sin placeholders` |
| string | `open_navigation_drawer` | — | `sin placeholders` |
| string | `open_page_again` | — | `sin placeholders` |
| string | `open_settings` | — | `sin placeholders` |
| string | `opened_by` | — | `sin placeholders` |
| string | `operating_system` | — | `sin placeholders` |
| string | `operation_failed` | — | `sin placeholders` |
| string | `or` | — | `sin placeholders` |
| string | `original` | — | `sin placeholders` |
| string | `original_language` | — | `sin placeholders` |
| string | `other` | — | `sin placeholders` |
| string | `overlay_tab_back_opens_drawer_description` | — | `sin placeholders` |
| string | `overlay_tab_back_opens_drawer_title` | — | `sin placeholders` |
| string | `overview` | — | `sin placeholders` |
| string | `package_version` | — | `sin placeholders` |
| string | `parent_folder` | — | `sin placeholders` |
| string | `partially_available` | — | `sin placeholders` |
| string | `password` | — | `sin placeholders` |
| string | `password` | — | `sin placeholders` |
| string | `path` | — | `sin placeholders` |
| string | `pause` | — | `sin placeholders` |
| string | `paused` | — | `sin placeholders` |
| string | `peers` | — | `sin placeholders` |
| string | `pem_certificate_content` | — | `sin placeholders` |
| string | `pending` | — | `sin placeholders` |
| string | `pending_request` | — | `sin placeholders` |
| string | `pending_requests` | — | `sin placeholders` |
| string | `per_server_breakdown` | — | `sin placeholders` |
| string | `physical_release` | — | `sin placeholders` |
| string | `physical_release_on` | — | `1:s` |
| string | `pieces` | — | `sin placeholders` |
| string | `pilot` | — | `sin placeholders` |
| string | `platform` | — | `sin placeholders` |
| string | `platforms` | — | `sin placeholders` |
| string | `play` | — | `sin placeholders` |
| string | `playback` | — | `sin placeholders` |
| string | `player` | — | `sin placeholders` |
| string | `playing` | — | `sin placeholders` |
| string | `plays` | — | `sin placeholders` |
| string | `plays_over_time` | — | `sin placeholders` |
| string | `plex` | — | `sin placeholders` |
| string | `plex_auth_token` | — | `sin placeholders` |
| string | `plex_server` | — | `sin placeholders` |
| string | `plex_server_version` | — | `sin placeholders` |
| string | `plex_sign_in_instructions` | — | `sin placeholders` |
| string | `plex_sign_in_link` | — | `sin placeholders` |
| string | `plex_url_placeholder` | — | `sin placeholders` |
| string | `popular_movies` | — | `sin placeholders` |
| string | `popular_movies` | — | `sin placeholders` |
| string | `popular_music` | — | `sin placeholders` |
| string | `popular_series` | — | `sin placeholders` |
| string | `popular_tv` | — | `sin placeholders` |
| string | `popularity` | — | `sin placeholders` |
| string | `popularity` | — | `sin placeholders` |
| string | `port` | — | `sin placeholders` |
| string | `poster_elevation` | — | `sin placeholders` |
| string | `poster_elevation_high` | — | `sin placeholders` |
| string | `poster_elevation_low` | — | `sin placeholders` |
| string | `poster_elevation_medium` | — | `sin placeholders` |
| string | `poster_elevation_none` | — | `sin placeholders` |
| string | `poster_radius` | — | `sin placeholders` |
| string | `poster_radius_large` | — | `sin placeholders` |
| string | `poster_radius_medium` | — | `sin placeholders` |
| string | `poster_radius_none` | — | `sin placeholders` |
| string | `poster_radius_small` | — | `sin placeholders` |
| string | `premier` | — | `sin placeholders` |
| string | `premiers_only` | — | `sin placeholders` |
| string | `press_again_to_exit` | — | `sin placeholders` |
| string | `previous_airing` | — | `sin placeholders` |
| string | `previous_month` | — | `sin placeholders` |
| string | `priority` | — | `sin placeholders` |
| string | `priority_dont_download` | — | `sin placeholders` |
| string | `priority_high` | — | `sin placeholders` |
| string | `priority_low` | — | `sin placeholders` |
| string | `priority_maximal` | — | `sin placeholders` |
| string | `priority_normal` | — | `sin placeholders` |
| string | `privacy` | — | `sin placeholders` |
| string | `processing` | — | `sin placeholders` |
| string | `product` | — | `sin placeholders` |
| string | `production_countries` | — | `sin placeholders` |
| string | `profile` | — | `sin placeholders` |
| string | `progress` | — | `sin placeholders` |
| string | `protocol` | — | `sin placeholders` |
| string | `provider_issues` | — | `sin placeholders` |
| string | `prowlarr` | — | `sin placeholders` |
| string | `prowlarr_description` | — | `sin placeholders` |
| string | `prowlarr_search_hint` | — | `sin placeholders` |
| string | `publisher` | — | `sin placeholders` |
| string | `python_version` | — | `sin placeholders` |
| string | `qbitt_description` | — | `sin placeholders` |
| string | `qr_code_expiration_note` | — | `sin placeholders` |
| string | `qr_code_expired` | — | `sin placeholders` |
| string | `qr_code_missing_timestamp` | — | `sin placeholders` |
| string | `qr_code_too_large` | — | `sin placeholders` |
| string | `quality` | — | `sin placeholders` |
| string | `quality_profile` | — | `sin placeholders` |
| string | `queue_move_bottom` | — | `sin placeholders` |
| string | `queue_move_down` | — | `sin placeholders` |
| string | `queue_move_top` | — | `sin placeholders` |
| string | `queue_move_up` | — | `sin placeholders` |
| string | `queue_priority` | — | `sin placeholders` |
| string | `queued` | — | `sin placeholders` |
| string | `quick_connect_instructions` | — | `sin placeholders` |
| string | `quick_connect_start` | — | `sin placeholders` |
| string | `quick_connect_waiting` | — | `sin placeholders` |
| string | `quick_request` | — | `sin placeholders` |
| string | `radarr_description` | — | `sin placeholders` |
| string | `rating` | — | `sin placeholders` |
| string | `ratio` | — | `sin placeholders` |
| string | `read_cert_file_failed` | — | `sin placeholders` |
| string | `reannounce` | — | `sin placeholders` |
| string | `reannounce_in` | — | `sin placeholders` |
| string | `recent` | — | `sin placeholders` |
| string | `recent_sessions` | — | `sin placeholders` |
| string | `recently_added` | — | `sin placeholders` |
| string | `recently_downloaded` | — | `sin placeholders` |
| string | `recheck` | — | `sin placeholders` |
| string | `recommended` | — | `sin placeholders` |
| string | `refresh` | — | `sin placeholders` |
| string | `relative_path` | — | `sin placeholders` |
| string | `release_date` | — | `sin placeholders` |
| string | `release_schedule` | — | `sin placeholders` |
| string | `released` | — | `sin placeholders` |
| string | `releases` | — | `sin placeholders` |
| string | `relevance` | — | `sin placeholders` |
| string | `remember_choice` | — | `sin placeholders` |
| string | `remote` | — | `sin placeholders` |
| string | `remote_only` | — | `sin placeholders` |
| string | `remote_vpn` | — | `sin placeholders` |
| string | `remove` | — | `sin placeholders` |
| string | `remove_audiobooks` | — | `sin placeholders` |
| string | `remove_download_generic` | — | `sin placeholders` |
| string | `remove_download_named` | — | `implicit-1:s` |
| string | `remove_downloads_count` | — | `implicit-1:d` |
| string | `remove_ebooks` | — | `sin placeholders` |
| string | `remove_from_blocklist` | — | `sin placeholders` |
| string | `remove_from_radarr` | — | `sin placeholders` |
| string | `remove_from_service` | — | `1:s` |
| string | `remove_from_service_confirm` | — | `1:s` |
| string | `remove_from_sonarr` | — | `sin placeholders` |
| string | `remove_navigation_tab_confirm` | — | `sin placeholders` |
| string | `reorganize_hide_sections` | — | `sin placeholders` |
| string | `replace_url_with_current` | — | `sin placeholders` |
| string | `report_an_issue` | — | `sin placeholders` |
| string | `report_issue` | — | `sin placeholders` |
| string | `request` | — | `sin placeholders` |
| string | `request_approved` | — | `sin placeholders` |
| string | `request_as` | — | `sin placeholders` |
| string | `request_auto_approve` | — | `sin placeholders` |
| string | `request_declined` | — | `sin placeholders` |
| string | `request_for_approval` | — | `sin placeholders` |
| string | `request_in_4k` | — | `sin placeholders` |
| string | `request_more` | — | `sin placeholders` |
| string | `request_no_permission` | — | `sin placeholders` |
| string | `request_will_auto_approve` | — | `sin placeholders` |
| string | `request_will_require_approval` | — | `sin placeholders` |
| string | `requested_by` | — | `sin placeholders` |
| string | `requests` | — | `sin placeholders` |
| string | `requests_label` | — | `sin placeholders` |
| string | `reset` | — | `sin placeholders` |
| string | `resolution` | — | `sin placeholders` |
| string | `restore` | — | `sin placeholders` |
| string | `restore_defaults` | — | `sin placeholders` |
| string | `restore_description` | — | `sin placeholders` |
| string | `restore_mode_file` | — | `sin placeholders` |
| string | `restore_mode_qr` | — | `sin placeholders` |
| string | `resume` | — | `sin placeholders` |
| string | `retry` | — | `sin placeholders` |
| string | `revenue` | — | `sin placeholders` |
| string | `root_folder` | — | `sin placeholders` |
| string | `rtorrent_description` | — | `sin placeholders` |
| string | `run_rss_sync` | — | `sin placeholders` |
| string | `sabnzbd_description` | — | `sin placeholders` |
| string | `sample_rate` | — | `sin placeholders` |
| string | `sampled` | — | `sin placeholders` |
| string | `sat` | — | `sin placeholders` |
| string | `save` | — | `sin placeholders` |
| string | `save_path` | — | `sin placeholders` |
| string | `save_path_optional` | — | `sin placeholders` |
| string | `saving_will_add_audiobook_support` | — | `sin placeholders` |
| string | `saving_will_add_ebook_support` | — | `sin placeholders` |
| string | `scan_qr_code` | — | `sin placeholders` |
| string | `scan_qr_code_description` | — | `sin placeholders` |
| string | `schedule` | — | `sin placeholders` |
| string | `search` | — | `sin placeholders` |
| string | `search_all` | — | `sin placeholders` |
| string | `search_all_missing` | — | `sin placeholders` |
| string | `search_artists` | — | `sin placeholders` |
| string | `search_books` | — | `sin placeholders` |
| string | `search_error` | — | `sin placeholders` |
| string | `search_filtered` | — | `sin placeholders` |
| string | `search_initiated` | — | `sin placeholders` |
| string | `search_media` | — | `sin placeholders` |
| string | `search_missing_volume` | — | `sin placeholders` |
| string | `search_monitored` | — | `sin placeholders` |
| string | `search_movies` | — | `sin placeholders` |
| string | `search_on_add_label` | — | `sin placeholders` |
| string | `search_placeholder` | — | `1:s` |
| string | `search_queued` | — | `sin placeholders` |
| string | `search_releases_placeholder` | — | `sin placeholders` |
| string | `search_result_cards` | — | `sin placeholders` |
| string | `search_result_cards_description` | — | `sin placeholders` |
| string | `search_results` | — | `sin placeholders` |
| string | `search_series` | — | `sin placeholders` |
| string | `search_show_banners` | — | `sin placeholders` |
| string | `search_show_banners_description` | — | `sin placeholders` |
| string | `search_show_instance_indicator_shadow` | — | `sin placeholders` |
| string | `search_show_instance_indicator_shadow_description` | — | `sin placeholders` |
| string | `season` | — | `sin placeholders` |
| string | `season_finale` | — | `sin placeholders` |
| string | `season_folders` | — | `sin placeholders` |
| string | `season_label` | — | `implicit-1:d` |
| string | `season_label_short` | — | `sin placeholders` |
| string | `season_pack` | — | `sin placeholders` |
| string | `seasons_header` | — | `sin placeholders` |
| string | `secure_https` | — | `sin placeholders` |
| string | `security_tls_settings` | — | `sin placeholders` |
| string | `see_more` | — | `sin placeholders` |
| string | `seeders` | — | `sin placeholders` |
| string | `seeders` | — | `sin placeholders` |
| string | `seeding` | — | `sin placeholders` |
| string | `seeds` | — | `sin placeholders` |
| string | `seerr` | — | `sin placeholders` |
| string | `seerr_description` | — | `sin placeholders` |
| string | `select_all` | — | `sin placeholders` |
| string | `select_artist` | — | `sin placeholders` |
| string | `select_book` | — | `sin placeholders` |
| string | `select_episode` | — | `sin placeholders` |
| string | `select_file` | — | `sin placeholders` |
| string | `select_folder` | — | `sin placeholders` |
| string | `select_items_to_export` | — | `sin placeholders` |
| string | `select_items_to_import` | — | `sin placeholders` |
| string | `select_media` | — | `sin placeholders` |
| string | `select_movie` | — | `sin placeholders` |
| string | `select_season` | — | `sin placeholders` |
| string | `select_series` | — | `sin placeholders` |
| string | `select_server` | — | `sin placeholders` |
| string | `selected_of_total_count` | — | `1:d, 2:d` |
| string | `selected_path` | — | `sin placeholders` |
| string | `series` | — | `sin placeholders` |
| string | `series_finale` | — | `sin placeholders` |
| string | `series_folder_imported` | — | `sin placeholders` |
| string | `series_monitoring` | — | `sin placeholders` |
| string | `series_type` | — | `sin placeholders` |
| string | `server` | — | `sin placeholders` |
| string | `server_name` | — | `sin placeholders` |
| string | `server_url` | — | `sin placeholders` |
| string | `servers` | — | `sin placeholders` |
| string | `service` | — | `sin placeholders` |
| string | `service_icons_description` | — | `sin placeholders` |
| string | `service_icons_title` | — | `sin placeholders` |
| string | `services` | — | `sin placeholders` |
| string | `services_description` | — | `sin placeholders` |
| string | `session` | — | `sin placeholders` |
| string | `session_details` | — | `sin placeholders` |
| string | `session_dl` | — | `1:s` |
| string | `session_downloaded` | — | `sin placeholders` |
| string | `session_up` | — | `1:s` |
| string | `session_uploaded` | — | `sin placeholders` |
| string | `sessions` | — | `sin placeholders` |
| string | `set_as_default` | — | `sin placeholders` |
| string | `settings` | — | `sin placeholders` |
| string | `setup_seerr_for_in_app_details` | — | `sin placeholders` |
| string | `seven_days` | — | `sin placeholders` |
| string | `share` | — | `sin placeholders` |
| string | `share_crash_log` | — | `sin placeholders` |
| string | `share_crash_log_message` | — | `sin placeholders` |
| string | `share_logs` | — | `sin placeholders` |
| string | `shortcuts_configuration` | — | `sin placeholders` |
| string | `show_banner_background` | — | `sin placeholders` |
| string | `show_external_ip_address` | — | `sin placeholders` |
| string | `show_full_details` | — | `sin placeholders` |
| string | `show_instance_info_card` | — | `1:s` |
| string | `show_overlay_items` | — | `sin placeholders` |
| string | `showing_cached_library` | — | `sin placeholders` |
| string | `shuffle` | — | `sin placeholders` |
| string | `sign_in` | — | `sin placeholders` |
| string | `sign_in_with_plex` | — | `sin placeholders` |
| string | `sign_out` | — | `sin placeholders` |
| string | `signed_in_as` | — | `implicit-1:s` |
| string | `similar` | — | `sin placeholders` |
| string | `simulate_crash` | — | `sin placeholders` |
| string | `single_episode` | — | `sin placeholders` |
| string | `size` | — | `sin placeholders` |
| string | `size_on_disk` | — | `sin placeholders` |
| string | `skip` | — | `sin placeholders` |
| string | `skip_redownload_message` | — | `sin placeholders` |
| string | `skip_redownload_title` | — | `sin placeholders` |
| string | `slow_instance` | — | `sin placeholders` |
| string | `smart_add_seerr_action_description` | — | `sin placeholders` |
| string | `smart_add_seerr_action_title` | — | `sin placeholders` |
| string | `smart_add_seerr_message` | — | `sin placeholders` |
| string | `smart_add_seerr_title` | — | `sin placeholders` |
| string | `sonarr_description` | — | `sin placeholders` |
| string | `sort` | — | `sin placeholders` |
| string | `sort_ascending` | — | `sin placeholders` |
| string | `sort_by` | — | `sin placeholders` |
| string | `sort_descending` | — | `sin placeholders` |
| string | `sort_order` | — | `sin placeholders` |
| string | `source_header` | — | `sin placeholders` |
| string | `special_version` | — | `sin placeholders` |
| string | `special_version_auto` | — | `sin placeholders` |
| string | `special_version_desc` | — | `sin placeholders` |
| string | `special_version_hardcover` | — | `sin placeholders` |
| string | `special_version_normal` | — | `sin placeholders` |
| string | `special_version_omnibus` | — | `sin placeholders` |
| string | `special_version_oneshot` | — | `sin placeholders` |
| string | `special_version_tpb` | — | `sin placeholders` |
| string | `special_version_volume_as_issue` | — | `sin placeholders` |
| string | `specials` | — | `sin placeholders` |
| string | `speeds` | — | `sin placeholders` |
| string | `ssid_get_error` | — | `sin placeholders` |
| string | `stalled` | — | `sin placeholders` |
| string | `standard` | — | `sin placeholders` |
| string | `start_paused` | — | `sin placeholders` |
| string | `start_search_for_missing_books` | — | `sin placeholders` |
| string | `start_week_on_monday` | — | `sin placeholders` |
| string | `start_week_on_monday_desc` | — | `sin placeholders` |
| string | `started` | — | `sin placeholders` |
| string | `startup_path` | — | `sin placeholders` |
| string | `state` | — | `sin placeholders` |
| string | `statistics` | — | `sin placeholders` |
| string | `status` | — | `sin placeholders` |
| string | `storage_breakdown` | — | `sin placeholders` |
| string | `storage_warnings` | — | `sin placeholders` |
| string | `stream` | — | `sin placeholders` |
| string | `stream_decision_direct_play` | — | `sin placeholders` |
| string | `stream_decision_direct_stream` | — | `sin placeholders` |
| string | `stream_decision_transcode` | — | `sin placeholders` |
| string | `stream_details` | — | `sin placeholders` |
| string | `stream_header` | — | `sin placeholders` |
| string | `stream_quality` | — | `sin placeholders` |
| string | `streams_label` | — | `sin placeholders` |
| string | `studios` | — | `sin placeholders` |
| string | `submit` | — | `sin placeholders` |
| string | `submit_request` | — | `sin placeholders` |
| string | `subtitle` | — | `sin placeholders` |
| string | `subtitle_format` | — | `sin placeholders` |
| string | `success` | — | `sin placeholders` |
| string | `sun` | — | `sin placeholders` |
| string | `surprise_me` | — | `sin placeholders` |
| string | `swipe_sensitivity` | — | `sin placeholders` |
| string | `swipe_sensitivity_description` | — | `1:d` |
| string | `switch_service` | — | `sin placeholders` |
| string | `switch_to_list_view` | — | `sin placeholders` |
| string | `switch_to_month_view` | — | `sin placeholders` |
| string | `sync_profile` | — | `sin placeholders` |
| string | `system` | — | `sin placeholders` |
| string | `system_info` | — | `sin placeholders` |
| string | `tab` | — | `sin placeholders` |
| string | `tags` | — | `sin placeholders` |
| string | `tautulli` | — | `sin placeholders` |
| string | `tautulli_description` | — | `sin placeholders` |
| string | `tba` | — | `sin placeholders` |
| string | `terminate` | — | `sin placeholders` |
| string | `terminate_stream` | — | `sin placeholders` |
| string | `terminate_stream_confirm` | — | `sin placeholders` |
| string | `terminate_stream_dialog_message` | — | `sin placeholders` |
| string | `terminate_stream_dialog_title` | — | `sin placeholders` |
| string | `terminate_stream_success` | — | `sin placeholders` |
| string | `test` | — | `sin placeholders` |
| string | `test_connection` | — | `sin placeholders` |
| string | `test_local_connection` | — | `sin placeholders` |
| string | `testing_connection` | — | `sin placeholders` |
| string | `theme` | — | `sin placeholders` |
| string | `thirty_days` | — | `sin placeholders` |
| string | `thu` | — | `sin placeholders` |
| string | `time_active` | — | `sin placeholders` |
| string | `timezone` | — | `sin placeholders` |
| string | `title` | — | `sin placeholders` |
| string | `title_last_first` | — | `sin placeholders` |
| string | `tls_custom_ca` | — | `sin placeholders` |
| string | `tls_system_default` | — | `sin placeholders` |
| string | `tls_trust_mode` | — | `sin placeholders` |
| string | `tls_trust_mode_description` | — | `sin placeholders` |
| string | `tmdb_links` | — | `sin placeholders` |
| string | `tmdb_links_description` | — | `sin placeholders` |
| string | `today` | — | `sin placeholders` |
| string | `today_plays` | — | `sin placeholders` |
| string | `today_stats` | — | `sin placeholders` |
| string | `toggle_monitored` | — | `sin placeholders` |
| string | `tomorrow` | — | `sin placeholders` |
| string | `top_genres` | — | `sin placeholders` |
| string | `top_movies` | — | `sin placeholders` |
| string | `top_music` | — | `sin placeholders` |
| string | `top_platforms` | — | `sin placeholders` |
| string | `top_tv` | — | `sin placeholders` |
| string | `top_watchers` | — | `sin placeholders` |
| string | `torrent_status_allocating` | — | `sin placeholders` |
| string | `torrent_status_checking` | — | `sin placeholders` |
| string | `torrent_status_checking_resume_data` | — | `sin placeholders` |
| string | `torrent_status_completed` | — | `sin placeholders` |
| string | `torrent_status_downloading` | — | `sin placeholders` |
| string | `torrent_status_downloading_metadata` | — | `sin placeholders` |
| string | `torrent_status_error` | — | `sin placeholders` |
| string | `torrent_status_fetching` | — | `sin placeholders` |
| string | `torrent_status_force_downloading` | — | `sin placeholders` |
| string | `torrent_status_force_downloading_metadata` | — | `sin placeholders` |
| string | `torrent_status_force_seeding` | — | `sin placeholders` |
| string | `torrent_status_missing_files` | — | `sin placeholders` |
| string | `torrent_status_moving` | — | `sin placeholders` |
| string | `torrent_status_paused` | — | `sin placeholders` |
| string | `torrent_status_propagating` | — | `sin placeholders` |
| string | `torrent_status_queued` | — | `sin placeholders` |
| string | `torrent_status_seeding` | — | `sin placeholders` |
| string | `torrent_status_stalled` | — | `sin placeholders` |
| string | `torrent_status_unknown` | — | `sin placeholders` |
| string | `total` | — | `sin placeholders` |
| string | `total_bandwidth` | — | `sin placeholders` |
| string | `total_plays` | — | `sin placeholders` |
| string | `total_size` | — | `sin placeholders` |
| string | `total_space` | — | `sin placeholders` |
| string | `tracearr` | — | `sin placeholders` |
| string | `tracearr_description` | — | `sin placeholders` |
| string | `tracearr_details_integration_description` | — | `sin placeholders` |
| string | `tracearr_details_integration_title` | — | `sin placeholders` |
| string | `track` | — | `sin placeholders` |
| string | `track_file_deleted` | — | `sin placeholders` |
| string | `track_file_imported` | — | `sin placeholders` |
| string | `trackers` | — | `sin placeholders` |
| string | `tracks_lowercase` | — | `sin placeholders` |
| string | `transcode` | — | `sin placeholders` |
| string | `transcoding` | — | `sin placeholders` |
| string | `transfer` | — | `sin placeholders` |
| string | `transmission_description` | — | `sin placeholders` |
| string | `trending` | — | `sin placeholders` |
| string | `trust_score` | — | `sin placeholders` |
| string | `trust_user_certificates` | — | `sin placeholders` |
| string | `trust_user_certificates_description` | — | `sin placeholders` |
| string | `tues` | — | `sin placeholders` |
| string | `type` | — | `sin placeholders` |
| string | `type_artist` | — | `sin placeholders` |
| string | `type_audiobook` | — | `sin placeholders` |
| string | `type_author` | — | `sin placeholders` |
| string | `type_movie` | — | `sin placeholders` |
| string | `type_person` | — | `sin placeholders` |
| string | `type_series` | — | `sin placeholders` |
| string | `type_volume` | — | `sin placeholders` |
| string | `unaired` | — | `sin placeholders` |
| string | `unavailable` | — | `sin placeholders` |
| string | `uncategorized` | — | `sin placeholders` |
| string | `unified_library_search_all_instances_description` | — | `sin placeholders` |
| string | `unified_library_search_all_instances_title` | — | `sin placeholders` |
| string | `unified_media` | — | `sin placeholders` |
| string | `unified_media_description` | — | `sin placeholders` |
| string | `universal_search` | — | `sin placeholders` |
| string | `unknown` | — | `sin placeholders` |
| string | `unknown_error` | — | `sin placeholders` |
| string | `unmonitor_specials` | — | `sin placeholders` |
| string | `unmonitored` | — | `sin placeholders` |
| string | `unwatched` | — | `sin placeholders` |
| string | `upcoming` | — | `sin placeholders` |
| string | `upcoming_movies` | — | `sin placeholders` |
| string | `upcoming_series` | — | `sin placeholders` |
| string | `update_available` | — | `sin placeholders` |
| string | `update_library` | — | `sin placeholders` |
| string | `update_monitoring` | — | `sin placeholders` |
| string | `upload_speed` | — | `sin placeholders` |
| string | `upload_time` | — | `sin placeholders` |
| string | `url` | — | `sin placeholders` |
| string | `use_colored_activity_cards` | — | `sin placeholders` |
| string | `use_colored_activity_cards_desc` | — | `sin placeholders` |
| string | `use_colored_calendar_cards` | — | `sin placeholders` |
| string | `use_colored_calendar_cards_desc` | — | `sin placeholders` |
| string | `use_current_network` | — | `sin placeholders` |
| string | `use_local_network` | — | `sin placeholders` |
| string | `user` | — | `sin placeholders` |
| string | `user_details` | — | `sin placeholders` |
| string | `user_info` | — | `sin placeholders` |
| string | `user_interface` | — | `sin placeholders` |
| string | `user_interface_description` | — | `sin placeholders` |
| string | `username` | — | `sin placeholders` |
| string | `users` | — | `sin placeholders` |
| string | `v10_title` | — | `sin placeholders` |
| string | `v11_title` | — | `sin placeholders` |
| string | `v12_title` | — | `sin placeholders` |
| string | `v13_title` | — | `sin placeholders` |
| string | `v14_title` | — | `sin placeholders` |
| string | `v15_title` | — | `sin placeholders` |
| string | `v16_title` | — | `sin placeholders` |
| string | `v17_title` | — | `sin placeholders` |
| string | `v18_title` | — | `sin placeholders` |
| string | `v19_title` | — | `sin placeholders` |
| string | `v1_title` | — | `sin placeholders` |
| string | `v20_title` | — | `sin placeholders` |
| string | `v21_title` | — | `sin placeholders` |
| string | `v22_title` | — | `sin placeholders` |
| string | `v23_title` | — | `sin placeholders` |
| string | `v2_title` | — | `sin placeholders` |
| string | `v3_title` | — | `sin placeholders` |
| string | `v4_title` | — | `sin placeholders` |
| string | `v5_title` | — | `sin placeholders` |
| string | `v6_title` | — | `sin placeholders` |
| string | `v7_title` | — | `sin placeholders` |
| string | `v8_title` | — | `sin placeholders` |
| string | `v9_title` | — | `sin placeholders` |
| string | `version` | — | `sin placeholders` |
| string | `version_label` | — | `1:s` |
| string | `video` | — | `sin placeholders` |
| string | `view_customization` | — | `sin placeholders` |
| string | `view_customization` | — | `sin placeholders` |
| string | `view_media` | — | `sin placeholders` |
| string | `view_profile` | — | `sin placeholders` |
| string | `view_release` | — | `sin placeholders` |
| string | `view_request` | — | `sin placeholders` |
| string | `view_web_gui` | — | `sin placeholders` |
| string | `viewers` | — | `sin placeholders` |
| string | `violations` | — | `sin placeholders` |
| string | `volume_folder` | — | `sin placeholders` |
| string | `volume_folder_desc` | — | `sin placeholders` |
| string | `waiting_for_plex` | — | `sin placeholders` |
| string | `wake` | — | `sin placeholders` |
| string | `wake_on_lan` | — | `sin placeholders` |
| string | `wake_packet_sent` | — | `1:s` |
| string | `wake_packet_sent_title` | — | `sin placeholders` |
| string | `wan` | — | `sin placeholders` |
| string | `wan_bandwidth` | — | `sin placeholders` |
| string | `wanted` | — | `sin placeholders` |
| string | `wanted_episodes` | — | `sin placeholders` |
| string | `wanted_movies` | — | `sin placeholders` |
| string | `wanted_subtitles` | — | `sin placeholders` |
| string | `warning` | — | `sin placeholders` |
| string | `wasted` | — | `sin placeholders` |
| string | `watch` | — | `sin placeholders` |
| string | `watch_on_emby` | — | `sin placeholders` |
| string | `watch_on_jellyfin` | — | `sin placeholders` |
| string | `watch_on_plex` | — | `sin placeholders` |
| string | `watch_time` | — | `sin placeholders` |
| string | `watch_time` | — | `sin placeholders` |
| string | `watch_trailer` | — | `sin placeholders` |
| string | `watched` | — | `sin placeholders` |
| string | `web_api_version` | — | `sin placeholders` |
| string | `website` | — | `sin placeholders` |
| string | `wed` | — | `sin placeholders` |
| string | `week` | — | `sin placeholders` |
| string | `weight` | — | `sin placeholders` |
| string | `welcome_to_arrmatey` | — | `sin placeholders` |
| string | `wifi_network_name` | — | `sin placeholders` |
| string | `wifi_network_placeholder` | — | `sin placeholders` |
| string | `wifi_ssid_description` | — | `sin placeholders` |
| string | `windows` | — | `sin placeholders` |
| string | `wol_devices` | — | `sin placeholders` |
| string | `year` | — | `sin placeholders` |
| string | `yes` | — | `sin placeholders` |
| string | `yes` | — | `sin placeholders` |
| string | `yesterday` | — | `sin placeholders` |

## Literales de interfaz encontrados

La clasificación es heurística. Los resultados se separan en texto estático traducible, texto mixto con interpolación (candidato a recurso con placeholders) y valores tipo ID/URL/ruta/número que se conservan como datos. Revisa manualmente cada candidato estático y mixto; elimina falsos positivos como nombres de animación, depuración o identificadores que parezcan texto. La búsqueda cubre componentes de texto conocidos en las carpetas de producción indicadas, no view models, atributos XML, componentes personalizados ni todos los constructores posibles; el inventario no afirma cobertura total del código.

| Plataforma | Archivos inspeccionados | Literales encontrados | Estáticos traducibles | Mixtos con interpolación | IDs/URLs/datos |
| --- | ---: | ---: | ---: | ---: | ---: |
| Android Compose | 383 | 245 | 108 | 120 | 17 |
| iOS SwiftUI | 317 | 227 | 68 | 156 | 3 |

### Candidatos por archivo y línea

| Plataforma | Ubicación | Clase | Literal |
| --- | --- | --- | --- |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/App.kt:80` | candidato estático traducible | `AppEntryTransition` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/calendar/CalendarDaySection.kt:83` | texto mixto con interpolación | `${date.month.name.take(3)} ${date.day}, ${date.year}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/calendar/CalendarMonthView.kt:213` | texto mixto con interpolación | `${currentMonth.month.name} ${currentMonth.year}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/calendar/EpisodeCalendarItem.kt:128` | texto mixto con interpolación | `S${episode.seasonNumber}E${episode.episodeNumber} • ${episode.title}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/ActivityItem.kt:258` | texto mixto con interpolación | `$remainingTimeLabel left` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/AlbumsArea.kt:72` | candidato estático traducible | `iconRotation` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/AlbumsArea.kt:104` | texto mixto con interpolación | `${statistics.trackFileCount}/${statistics.totalTrackCount}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/ArrSkeletons.kt:46` | candidato estático traducible | `SkeletonPulse` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/ArrSkeletons.kt:55` | candidato estático traducible | `SkeletonTone` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/BooksArea.kt:375` | texto mixto con interpolación | `$BULLET${book.releaseDate?.format(` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/BooksArea.kt:461` | candidato estático traducible | `iconRotation` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/BooksArea.kt:485` | texto mixto con interpolación | `${bookSeries.links.size} books` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/CircularCheckbox.kt:30` | candidato estático traducible | `CheckboxColor` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/CircularCheckbox.kt:35` | candidato estático traducible | `BorderColor` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/ComicIssuesArea.kt:148` | texto mixto con interpolación | `$BULLET$releaseDate` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/ConfirmDeleteAlert.kt:66` | texto mixto con interpolación | `${mokoString(MR.strings.instances)}: $instanceLabel` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/ConfirmableButton.kt:61` | candidato estático traducible | `ConfirmableButtonContent` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/DiskSpaceSection.kt:127` | texto mixto con interpolación | `${usedSpace.bytesAsFileSizeString()} / ${disk.totalSpace.bytesAsFileSizeString()}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/DiskSpaceSection.kt:132` | texto mixto con interpolación | `${(disk.usedPercentage * 100).toInt()}%` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/DownloadedMediaItemView.kt:221` | texto mixto con interpolación | `Downloaded ${date.format(` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/EpisodeRow.kt:233` | candidato estático traducible | `Watched` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/EpisodeRow.kt:316` | candidato estático traducible | `Play` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/EpisodeRow.kt:348` | candidato estático traducible | `Releases` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/EpisodeRow.kt:369` | candidato estático traducible | `Search` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/EpisodeRow.kt:394` | candidato estático traducible | `EpisodeBookmarkIconAnimation` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/InstancePresenceChips.kt:151` | texto mixto con interpolación | `• $statusText` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/MediaInstanceFilterRow.kt:131` | texto mixto con interpolación | `chip_bg_${filter.id}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/MediaList.kt:884` | texto mixto con interpolación | `${item.issuesDownloaded}/${item.issueCount}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/MediaList.kt:942` | texto mixto con interpolación | `${item.episodeFileCount}/${item.episodeCount}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/MediaList.kt:1118` | texto mixto con interpolación | `${item.bookFileCount}/${item.bookCount}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/MediaList.kt:1205` | candidato estático traducible | `Mock Studio` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/MediaList.kt:1206` | candidato estático traducible | `Mock Quality` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/MediaList.kt:1207` | candidato estático traducible | `Any • 1080p • HD` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/PersonDetailsHeader.kt:53` | candidato estático traducible | `BackdropSlideshow` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/ProgressBox.kt:55` | candidato estático traducible | `gradientProgress` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/SeasonsArea.kt:98` | candidato estático traducible | `iconRotation` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/SeasonsArea.kt:267` | candidato estático traducible | `SeasonBookmarkIconAnimation` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/SecurityTlsArea.kt:284` | texto mixto con interpolación | `${mokoString(MR.strings.cert_common_name)}: $cn` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/SecurityTlsArea.kt:308` | texto mixto con interpolación | `${mokoString(MR.strings.cert_domains_ips)}: ${cert.subjectAlternativeNames.joinToString(` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/SecurityTlsArea.kt:316` | texto mixto con interpolación | `${mokoString(MR.strings.cert_issuer)}: $issuer` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/SecurityTlsArea.kt:324` | texto mixto con interpolación | `${mokoString(MR.strings.cert_valid_until)}: $notAfter` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/SelectionFloatingToolbar.kt:74` | candidato estático traducible | `SelectionFloatingToolbarVisibility` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/ServiceSelectionCard.kt:128` | dato dinámico/ID/URL | `SSL` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/SlidableWantedItem.kt:68` | candidato estático traducible | `WantedSlideOffset` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/UpdateCard.kt:75` | texto mixto con interpolación | `${mokoString(MR.strings.version)}: $currentVersion` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/ViewTypeMenuButton.kt:32` | texto mixto con interpolación | `Switch to ${newType.name} view` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/appbar/FloatingNavigationBar.kt:218` | candidato estático traducible | `FloatingBarActionVisibility` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/appbar/FloatingNavigationBar.kt:227` | candidato estático traducible | `FloatingBarActionContainerColor` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/appbar/FloatingNavigationBar.kt:232` | candidato estático traducible | `FloatingBarActionContentColor` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/appbar/FloatingNavigationBar.kt:269` | candidato estático traducible | `FloatingBarActionIconAnimation` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/appbar/FloatingNavigationBar.kt:317` | candidato estático traducible | `FloatingNavItemPadding` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/appbar/FloatingNavigationBar.kt:323` | candidato estático traducible | `FloatingNavItemContainerColor` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/appbar/FloatingNavigationBar.kt:329` | candidato estático traducible | `FloatingNavItemContentColor` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/bazarr/BazarrSubtitleSearchSheet.kt:126` | texto mixto con interpolación | `· ${result.score}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/buttons/MediaDetailsActions.kt:264` | texto mixto con interpolación | `${mokoString(option.label)} (${option.serverName})` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/CompactDownloadItem.kt:92` | texto mixto con interpolación | `${(item.progress * 100).toInt()}%` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/CompactDownloadItem.kt:114` | texto mixto con interpolación | `${item.size.bytesAsFileSizeString()} \| ${item.downloadSpeed.bytesAsFileSizeString()}/s` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/CompactDownloadItem.kt:124` | texto mixto con interpolación | `${mokoString(MR.strings.session_uploaded)}: ${sessionUp.bytesAsFileSizeString()}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/CompactDownloadItem.kt:132` | texto mixto con interpolación | `${mokoString(MR.strings.session_downloaded)}: ${sessionDl.bytesAsFileSizeString()}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/CompactDownloadItem.kt:140` | texto mixto con interpolación | `${mokoString(MR.strings.session_uploaded)}: ${sessionUp.bytesAsFileSizeString()}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/DownloadQueueItem.kt:279` | texto mixto con interpolación | `$ARROW_DOWN ${item.downloadSpeed.bytesAsFileSizeString()}/s` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/DownloadQueueItem.kt:294` | texto mixto con interpolación | `$ARROW_UP ${item.uploadSpeed.bytesAsFileSizeString()}/s` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/DownloadQueueItem.kt:309` | texto mixto con interpolación | `${mokoString(MR.strings.eta)}: ${item.etaString}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/DownloadQueueItem.kt:324` | texto mixto con interpolación | `${mokoString(MR.strings.session_uploaded)}: ${sessUp.bytesAsFileSizeString()}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/DownloadQueueItem.kt:349` | texto mixto con interpolación | `${item.downloaded.bytesAsFileSizeString()} / ${item.size.bytesAsFileSizeString()}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/DownloadQueueItem.kt:354` | texto mixto con interpolación | `${(item.progress * 100).toInt()}%` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/DownloadTableView.kt:132` | texto mixto con interpolación | `${mokoString(MR.strings.progress)} / ${mokoString(MR.strings.size)}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/DownloadTableView.kt:287` | texto mixto con interpolación | `${(item.progress * 100).toInt()}% • ${item.size.bytesAsFileSizeString()}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/DownloadTableView.kt:295` | texto mixto con interpolación | `$ARROW_DOWN ${item.downloadSpeed.bytesAsFileSizeString()}/s` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/DownloadTableView.kt:300` | texto mixto con interpolación | `$ARROW_UP ${item.uploadSpeed.bytesAsFileSizeString()}/s` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/DownloadTableView.kt:321` | texto mixto con interpolación | `${mokoString(MR.strings.ratio)} ${(round(r * 100.0) / 100.0)}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/GridDownloadItem.kt:221` | texto mixto con interpolación | `${item.downloaded.bytesAsFileSizeString()} / ${item.size.bytesAsFileSizeString()} (${(item.progress * 100).toInt()}%)` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/GridDownloadItem.kt:228` | texto mixto con interpolación | `${mokoString(MR.strings.eta)}: $etaFormatted` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/GridDownloadItem.kt:244` | texto mixto con interpolación | `$ARROW_DOWN ${item.downloadSpeed.bytesAsFileSizeString()}/s` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/GridDownloadItem.kt:249` | texto mixto con interpolación | `$ARROW_UP ${item.uploadSpeed.bytesAsFileSizeString()}/s` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/GridDownloadItem.kt:258` | texto mixto con interpolación | `${mokoString(MR.strings.ratio)}: ${(round(r * 100.0) / 100.0)}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/GridDownloadItem.kt:276` | texto mixto con interpolación | `${mokoString(MR.strings.session_uploaded)}: ${sessUp.bytesAsFileSizeString()}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/GridDownloadItem.kt:283` | texto mixto con interpolación | `${mokoString(MR.strings.session_downloaded)}: ${sessDl.bytesAsFileSizeString()}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/details/FilesTabContent.kt:69` | texto mixto con interpolación | `${mokoString(file.priority.resource)} • ${file.size.bytesAsFileSizeString()} • ${(file.progress * 100).toInt()}%` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/details/OverviewTabContent.kt:88` | texto mixto con interpolación | `${item.downloaded.bytesAsFileSizeString()} / ${item.size.bytesAsFileSizeString()} • ${(item.progress * 100).toInt()}% • ${String.format(` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/details/OverviewTabContent.kt:118` | texto mixto con interpolación | `$ARROW_DOWN ${item.downloadSpeed.bytesAsFileSizeString()}/s` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/details/OverviewTabContent.kt:124` | texto mixto con interpolación | `$ARROW_UP ${item.uploadSpeed.bytesAsFileSizeString()}/s` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/details/PeersTabContent.kt:46` | texto mixto con interpolación | `${peer.ip}:${peer.port}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/downloads/details/PeersTabContent.kt:59` | texto mixto con interpolación | `$ARROW_DOWN ${peer.downloadSpeed.bytesAsFileSizeString()}/s  $ARROW_UP ${peer.uploadSpeed.bytesAsFileSizeString()}/s  •  ${(peer.progress * 100).toInt()}%` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/mediaserver/MediaServerSourceChips.kt:101` | texto mixto con interpolación | `• $statusText` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/mediaserver/MediaServerSpecsCard.kt:137` | texto mixto con interpolación | `${(progress * 100).toInt()}% watched` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/mediaserver/MediaServerSpecsCard.kt:144` | texto mixto con interpolación | `$mins min left` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/mediaserver/MediaServerSpecsCard.kt:169` | texto mixto con interpolación | `$epWatched / $epTotal episodes watched ($percent%)` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/navigation/TwoPaneMasterDetailNavDisplay.kt:90` | candidato estático traducible | `DetailPaneProgress` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/tracearr/TracearrMediaAnalyticsComponents.kt:242` | texto mixto con interpolación | `${mokoPlural(                                     MR.plurals.plays_count,                                     serverStat.plays.toInt(),                                     serverStat.plays.toInt(),                                 )} • ${(serverStat.watchTimeMs / 1000 / 60).toInt().formatMinutesAsRuntime()}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/tracearr/TracearrMediaAnalyticsComponents.kt:361` | texto mixto con interpolación | `${mokoPlural(                         MR.plurals.plays_count,                         watcher.plays.toInt(),                         watcher.plays.toInt(),                     )} • ${(watcher.watchTimeMs / 1000 / 60).toInt().formatMinutesAsRuntime()}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/tracearr/TracearrMediaAnalyticsComponents.kt:384` | texto mixto con interpolación | `$pct%` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/components/unifiedmedia/menus/MediaActionsToolbarMenus.kt:95` | texto mixto con interpolación | `${mokoString(option.label)} (${option.serverName})` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/helpers/FormFactorPreviews.kt:34` | candidato estático traducible | `ArrMatey Adaptive Multi-Device Layout Preview` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/AddEditCustomWebpageScreen.kt:159` | dato dinámico/ID/URL | `https://example.com` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/AddEditDownloadClientScreen.kt:195` | dato dinámico/ID/URL | `save_button` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/AddEditDownloadClientScreen.kt:250` | candidato estático traducible | `Connection Failed` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/AddEditDownloadClientScreen.kt:550` | texto mixto con interpolación | `http://192.168.1.100:$defaultPort` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/AddEditDownloadClientScreen.kt:569` | candidato estático traducible | `MyHomeWiFi, MyHomeWiFi_5G` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/AddEditWolDeviceScreen.kt:140` | candidato estático traducible | `My Media Server` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/AddEditWolDeviceScreen.kt:150` | candidato estático traducible | `00:11:22:33:44:55` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/AddEditWolDeviceScreen.kt:160` | candidato estático traducible | `255.255.255.255` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/AddEditWolDeviceScreen.kt:174` | dato dinámico/ID/URL | `9` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/AddInstanceScreen.kt:108` | dato dinámico/ID/URL | `save_button` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/ArrConfigurationScreen.kt:720` | dato dinámico/ID/URL | `X-Custom-Header` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/ArrConfigurationScreen.kt:729` | candidato estático traducible | `value` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/ArrConfigurationScreen.kt:750` | candidato estático traducible | `iconRotation` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/ArrConfigurationScreen.kt:834` | candidato estático traducible | `Done icon` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/ArrConfigurationScreen.kt:996` | texto mixto con interpolación | `http://192.168.1.100:$defaultPort` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/ArrConfigurationScreen.kt:1015` | candidato estático traducible | `MyHomeWiFi, MyHomeWiFi_5G` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/ArrLibraryScreen.kt:296` | candidato estático traducible | `SelectionTopBarAnimation` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/BazarrDetailsScreen.kt:495` | candidato estático traducible | `iconRotation` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/BookDetailsScreen.kt:242` | texto mixto con interpolación | `$pageCount pages` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/EditInstanceScreen.kt:122` | dato dinámico/ID/URL | `save_button` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/EpisodeDetailsScreen.kt:197` | candidato estático traducible | `Watch` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/ProwlarrIndexersScreen.kt:269` | dato dinámico/ID/URL | `RSS` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/ProwlarrSearchScreen.kt:247` | candidato estático traducible | `•` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/ProwlarrSearchScreen.kt:255` | candidato estático traducible | `•` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/ProwlarrSearchScreen.kt:258` | texto mixto con interpolación | `${result.age}d` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/ProwlarrSearchScreen.kt:267` | texto mixto con interpolación | `↑${result.seeders ?: 0}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/ProwlarrSearchScreen.kt:273` | texto mixto con interpolación | `↓${result.leechers ?: 0}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/SettingsScreen.kt:293` | candidato estático traducible | `Development Settings` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/ShortcutsCustomizationScreen.kt:219` | candidato estático traducible | `Move Up` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/ShortcutsCustomizationScreen.kt:226` | candidato estático traducible | `Move Down` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/ShortcutsCustomizationScreen.kt:234` | candidato estático traducible | `Disable Shortcut` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/ShortcutsCustomizationScreen.kt:290` | candidato estático traducible | `Enable Shortcut` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/TabCustomizationScreen.kt:74` | candidato estático traducible | `Reset` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/TabCustomizationScreen.kt:266` | candidato estático traducible | `Move Up` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/TabCustomizationScreen.kt:273` | candidato estático traducible | `Move Down` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/TabCustomizationScreen.kt:282` | candidato estático traducible | `Move to Drawer` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/TabCustomizationScreen.kt:330` | candidato estático traducible | `Move Up` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/TabCustomizationScreen.kt:337` | candidato estático traducible | `Move Down` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/TabCustomizationScreen.kt:346` | candidato estático traducible | `Promote to Nav Bar` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/TabCustomizationScreen.kt:361` | candidato estático traducible | `Hide Tab` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/TabCustomizationScreen.kt:404` | candidato estático traducible | `Restore Tab` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/TautulliStatsScreen.kt:235` | texto mixto con interpolación | `${index + 1}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/TracearrUserScreen.kt:513` | texto mixto con interpolación | `$g (${genreStat.plays})` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/TracearrUsersScreen.kt:381` | texto mixto con interpolación | `$genreText (${genre.plays})` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/UnifiedLibraryScreen.kt:286` | candidato estático traducible | `SelectionTopBarAnimation` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/UnifiedMediaDetailsScreen.kt:427` | candidato estático traducible | `MonitoredIcon` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/UnifiedSearchScreen.kt:166` | texto mixto con interpolación | `No ${selectedFilter?.displayName} results found` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/AddDashboardCardSheet.kt:190` | candidato estático traducible | `ServiceSectionChevron` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/CombinedDashboard.kt:825` | candidato estático traducible | `Move Card Up` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/CombinedDashboard.kt:850` | candidato estático traducible | `Move Card Down` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/DashboardActiveStreamsSection.kt:166` | texto mixto con interpolación | `$serverOrInstance • ` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/DashboardActiveStreamsSection.kt:198` | texto mixto con interpolación | `$percent%` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/DashboardBazarrSection.kt:53` | candidato estático traducible | `BazarrCardBackgroundAnimation` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/DashboardBazarrSection.kt:58` | candidato estático traducible | `BazarrCardPaddingAnimation` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/DashboardDiscoverFeedSection.kt:192` | candidato estático traducible | `DiscoverFeedCarouselTransition` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/DashboardDiscoverQuickPickSection.kt:86` | candidato estático traducible | `ShuffleRotation` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/DashboardDiscoverQuickPickSection.kt:151` | candidato estático traducible | `QuickPickTransition` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/DashboardDiscoverQuickPickSection.kt:222` | texto mixto con interpolación | `${(voteAverage * 10).toInt() / 10.0}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/DashboardDiscoverSpotlightSection.kt:236` | candidato estático traducible | `SpotlightBannerOverlayTransition` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/DashboardDiscoverSpotlightSection.kt:350` | texto mixto con interpolación | `${(voteAverage * 10).toInt() / 10.0}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/DashboardDiscoverSpotlightSection.kt:388` | candidato estático traducible | `SpotlightContentTransition` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/DashboardDownloadClientsSection.kt:115` | texto mixto con interpolación | `${clientState.activeDownloadsCount} ${mokoString(MR.strings.downloads)}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/DashboardDownloadClientsSection.kt:160` | texto mixto con interpolación | `${transferInfo.downloadSpeed.bytesAsFileSizeString()}/s` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/DashboardDownloadClientsSection.kt:185` | texto mixto con interpolación | `${transferInfo.uploadSpeed.bytesAsFileSizeString()}/s` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/DashboardDownloadClientsSection.kt:219` | texto mixto con interpolación | `${totalDownloadSpeed.bytesAsFileSizeString()}/s` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/DashboardDownloadClientsSection.kt:239` | texto mixto con interpolación | `${(download.progress * 100).toInt()}%` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/DashboardDownloadClientsSection.kt:251` | texto mixto con interpolación | `${download.downloaded.bytesAsFileSizeString()} / ${download.size.bytesAsFileSizeString()}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/DashboardDownloadClientsSection.kt:258` | texto mixto con interpolación | `↓ ${download.downloadSpeed.bytesAsFileSizeString()}/s` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/DashboardOverviewCards.kt:57` | candidato estático traducible | `ArrOverviewCardBackgroundAnimation` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/DashboardOverviewCards.kt:62` | candidato estático traducible | `ArrOverviewCardPaddingAnimation` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/DashboardProwlarrSection.kt:53` | candidato estático traducible | `ProwlarrCardBackgroundAnimation` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/DashboardProwlarrSection.kt:58` | candidato estático traducible | `ProwlarrCardPaddingAnimation` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/DashboardRecentActivitySection.kt:144` | texto mixto con interpolación | `$it • ` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/DashboardSeerrSection.kt:55` | candidato estático traducible | `SeerrCardBackgroundAnimation` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/DashboardSeerrSection.kt:60` | candidato estático traducible | `SeerrCardPaddingAnimation` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/InstanceDashboardSection.kt:157` | texto mixto con interpolación | `${state.totalItems} Items • ` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/InstanceDashboardSection.kt:187` | texto mixto con interpolación | `${state.healthItems.size}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/InstanceDashboardSection.kt:213` | texto mixto con interpolación | `${state.healthItems.size}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/InstanceDashboardSection.kt:275` | texto mixto con interpolación | `${usedSpace.bytesAsFileSizeString()} / ${disk.totalSpace.bytesAsFileSizeString()}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/dashboard/InstanceDashboardSection.kt:280` | texto mixto con interpolación | `(${(disk.usedPercentage * 100).toInt()}%)` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/home/HomeBottomNavBar.kt:126` | candidato estático traducible | `BottomNavIndicatorColor` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/home/HomeBottomNavBar.kt:137` | candidato estático traducible | `BottomNavIconColor` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/home/HomeBottomNavBar.kt:148` | candidato estático traducible | `BottomNavTextColor` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/home/HomeDrawerContent.kt:196` | candidato estático traducible | `IconTransition` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/home/HomeMainContent.kt:34` | candidato estático traducible | `OverlayTransition` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/home/HomeNavigationRail.kt:182` | candidato estático traducible | `RailNavIndicatorColor` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/home/HomeNavigationRail.kt:193` | candidato estático traducible | `RailNavIconColor` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/home/HomeNavigationRail.kt:204` | candidato estático traducible | `RailNavTextColor` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/monitoring/PlaybackHistoryCard.kt:247` | texto mixto con interpolación | `$serverName · $decisionText` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/monitoring/PlaybackHistoryCard.kt:342` | candidato estático traducible | `Inception` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/monitoring/PlaybackHistoryCard.kt:345` | dato dinámico/ID/URL | `2010` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/monitoring/PlaybackHistoryCard.kt:362` | candidato estático traducible | `The Pothole` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/monitoring/PlaybackHistoryCard.kt:365` | candidato estático traducible | `S08 E16 · The Pothole` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/monitoring/PlaybackHistoryCard.kt:382` | candidato estático traducible | `Smells Like Teen Spirit` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/monitoring/PlaybackHistoryCard.kt:385` | candidato estático traducible | `Nirvana · Nevermind · Smells Like Teen Spirit` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/monitoring/PlaybackStreamCard.kt:338` | texto mixto con interpolación | `-${formatTimeMs(remainingMs)}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/monitoring/PlaybackStreamCard.kt:357` | texto mixto con interpolación | `$serverName · $location` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/monitoring/PlaybackStreamCard.kt:445` | candidato estático traducible | `Inception` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/monitoring/PlaybackStreamCard.kt:466` | candidato estático traducible | `The Pothole` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/monitoring/PlaybackStreamCard.kt:468` | candidato estático traducible | `S08 E16 · The Pothole` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/monitoring/PlaybackStreamCard.kt:487` | candidato estático traducible | `Smells Like Teen Spirit` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/monitoring/PlaybackStreamCard.kt:489` | candidato estático traducible | `Nirvana · Nevermind · Smells Like Teen Spirit` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/onboarding/AddDownloadClientSheet.kt:147` | dato dinámico/ID/URL | `save_button` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/onboarding/AddDownloadClientSheet.kt:310` | dato dinámico/ID/URL | `password_visibility` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/onboarding/AddInstanceSheet.kt:126` | dato dinámico/ID/URL | `save_button` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/onboarding/InstancesSetupPage.kt:111` | texto mixto con interpolación | `${mokoString(MR.strings.services)} (${instances.size})` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/onboarding/InstancesSetupPage.kt:184` | dato dinámico/ID/URL | `SSL` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/onboarding/InstancesSetupPage.kt:212` | texto mixto con interpolación | `${mokoString(MR.strings.download_clients)} (${downloadClients.size})` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/onboarding/InstancesSetupPage.kt:285` | dato dinámico/ID/URL | `SSL` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/onboarding/InstancesSetupPage.kt:313` | texto mixto con interpolación | `${mokoString(MR.strings.media_servers)} (${mediaServers.size})` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/onboarding/InstancesSetupPage.kt:386` | dato dinámico/ID/URL | `SSL` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/onboarding/NavigationSetupPage.kt:215` | texto mixto con interpolación | `${visibleTabs.size} / 5` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/onboarding/NavigationSetupPage.kt:297` | texto mixto con interpolación | `$position` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/onboarding/NavigationSetupPage.kt:440` | texto mixto con interpolación | `${index + 1}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/onboarding/NavigationSetupPage.kt:480` | candidato estático traducible | `Move Up` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/onboarding/NavigationSetupPage.kt:491` | candidato estático traducible | `Move Down` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/settings/ExportDialog.kt:227` | texto mixto con interpolación | `${exportState.selectedInstanceIds.size}/${exportState.instances.size}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/settings/ExportDialog.kt:272` | texto mixto con interpolación | `${exportState.selectedDownloadClientIds.size}/${exportState.downloadClients.size}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/settings/ExportDialog.kt:317` | texto mixto con interpolación | `${exportState.selectedCustomWebpageIds.size}/${exportState.customWebpages.size}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/settings/ExportDialog.kt:362` | texto mixto con interpolación | `${exportState.selectedMediaServerIds.size}/${exportState.mediaServers.size}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/settings/GenerateQrCodeSheet.kt:142` | candidato estático traducible | `QR Code` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/settings/GenerateQrCodeSheet.kt:271` | texto mixto con interpolación | `${exportState.selectedInstanceIds.size}/${exportState.instances.size}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/settings/GenerateQrCodeSheet.kt:316` | texto mixto con interpolación | `${exportState.selectedDownloadClientIds.size}/${exportState.downloadClients.size}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/settings/GenerateQrCodeSheet.kt:361` | texto mixto con interpolación | `${exportState.selectedCustomWebpageIds.size}/${exportState.customWebpages.size}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/settings/GenerateQrCodeSheet.kt:406` | texto mixto con interpolación | `${exportState.selectedMediaServerIds.size}/${exportState.mediaServers.size}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/settings/ImportDialog.kt:286` | texto mixto con interpolación | `${importState.selectedInstanceIndices.size}/${backup.instances.size}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/settings/ImportDialog.kt:331` | texto mixto con interpolación | `${importState.selectedDownloadClientIndices.size}/${backup.downloadClients.size}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/settings/ImportDialog.kt:376` | texto mixto con interpolación | `${importState.selectedCustomWebpageIndices.size}/${backup.customWebpages.size}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/settings/ImportDialog.kt:421` | texto mixto con interpolación | `${importState.selectedMediaServerIndices.size}/${backup.mediaServers.size}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/tracearr/TracearrDashboardStatsSection.kt:72` | candidato estático traducible | `TracearrCardBackgroundAnimation` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/tracearr/TracearrDashboardStatsSection.kt:77` | candidato estático traducible | `TracearrCardPaddingAnimation` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/tracearr/TracearrHistoryCard.kt:265` | texto mixto con interpolación | `$serverName · $decisionText` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/tracearr/TracearrHistoryTable.kt:279` | texto mixto con interpolación | `$percentInt%` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/tracearr/TracearrStreamCard.kt:328` | texto mixto con interpolación | `-${formatTimeMs(remainingMs)}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/tracearr/TracearrStreamCard.kt:347` | texto mixto con interpolación | `$serverName · $location` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/tracearr/TracearrStreamDetailsSheet.kt:281` | texto mixto con interpolación | `$typeLabel$yearText` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/tracearr/TracearrStreamDetailsSheet.kt:339` | texto mixto con interpolación | `$progressPercent%` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/tracearr/TracearrStreamDetailsSheet.kt:433` | texto mixto con interpolación | `· $sName` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/screens/tracearr/TracearrStreamDetailsSheet.kt:845` | candidato estático traducible | `→` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/sheets/DiscoverSectionCustomizationSheet.kt:147` | candidato estático traducible | `Move Up` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/sheets/DiscoverSectionCustomizationSheet.kt:163` | candidato estático traducible | `Move Down` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/sheets/DiscoverSectionCustomizationSheet.kt:183` | candidato estático traducible | `Hide Section` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/sheets/DiscoverSectionCustomizationSheet.kt:240` | candidato estático traducible | `Show Section` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/sheets/MediaRequestOrAddSheet.kt:377` | candidato estático traducible | `RequestOrAddContentCrossfade` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/sheets/MediaRequestOrAddSheet.kt:651` | candidato estático traducible | `ActionButtonCrossfade` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/sheets/QueueItemInfoSheet.kt:113` | texto mixto con interpolación | `$remainingTime left` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/sheets/SelectEpisodeDialog.kt:242` | texto mixto con interpolación | `E${ep.episodeNumber}` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/sheets/TabCustomizationSheet.kt:68` | candidato estático traducible | `Reset` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/tabs/DiscoverTab.kt:194` | texto mixto con interpolación | `No ${selectedFilter.displayName} results found` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/tabs/DownloadsTab.kt:423` | dato dinámico/ID/URL | `downloads_bottom_padding` |
| Android Compose | `composeApp/src/androidMain/kotlin/com/dnfapps/arrmatey/ui/tabs/activity/ActiveQueueTabContent.kt:69` | dato dinámico/ID/URL | `active_queue_bottom_padding` |
| iOS SwiftUI | `iosApp/iosApp/ContentView.swift:126` | candidato estático traducible | `ArrMatey` |
| iOS SwiftUI | `iosApp/iosApp/ContentView.swift:204` | candidato estático traducible | `Media` |
| iOS SwiftUI | `iosApp/iosApp/ContentView.swift:212` | candidato estático traducible | `Activity` |
| iOS SwiftUI | `iosApp/iosApp/ContentView.swift:220` | candidato estático traducible | `Management` |
| iOS SwiftUI | `iosApp/iosApp/ContentView.swift:228` | candidato estático traducible | `Web Pages` |
| iOS SwiftUI | `iosApp/iosApp/Views/Calendar/CalendarDayCell.swift:27` | texto mixto con interpolación | `\(date.day)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Calendar/CalendarDaySection.swift:49` | texto mixto con interpolación | `\(totalItems)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Calendar/CalendarFilterMenu.swift:37` | candidato estático traducible | `contentfilter` |
| iOS SwiftUI | `iosApp/iosApp/Views/Calendar/EpisodeCalendarItem.swift:78` | texto mixto con interpolación | `S\(episode.seasonNumber)E\(episode.episodeNumber) • \(episode.title ?? ` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/AlbumHeaderView.swift:50` | candidato estático traducible | `Releases` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/ArrConfigurationView.swift:608` | dato dinámico/ID/URL | `300` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/ArrConfigurationView.swift:692` | texto mixto con interpolación | `http://192.168.1.100:\(instanceType.defaultPort)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/ArrConfigurationView.swift:707` | candidato estático traducible | `MyHomeWiFi, MyGuestWiFi` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/ArrLibraryView.swift:390` | candidato estático traducible | `Select` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/ArtistDetailsView.swift:81` | texto mixto con interpolación | `\(item.trackFileCount)/\(item.trackCount)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/AuthorDetailsView.swift:81` | texto mixto con interpolación | `\(item.bookFileCount)/\(item.bookCount)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/BazarrSubtitleSearchSheet.swift:70` | texto mixto con interpolación | `· \(result.score)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/BooksArea.swift:212` | texto mixto con interpolación | `\(pos). ` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/BooksArea.swift:244` | texto mixto con interpolación | ` \u{2022} \(releaseDate.format(pattern: ` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/BooksArea.swift:315` | texto mixto con interpolación | `\(bookSeries.links.count) books` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/CertificateDetailsView.swift:50` | texto mixto con interpolación | `\(MR.strings().cert_common_name.localized()): \(cn)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/CertificateDetailsView.swift:66` | texto mixto con interpolación | `\(MR.strings().cert_domains_ips.localized()): \(cert.subjectAlternativeNames.joined(separator: ` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/CertificateDetailsView.swift:72` | texto mixto con interpolación | `\(MR.strings().cert_issuer.localized()): \(issuer)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/CertificateDetailsView.swift:78` | texto mixto con interpolación | `\(MR.strings().cert_valid_until.localized()): \(notAfter)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/ComicIssuesArea.swift:43` | texto mixto con interpolación | `#\(issue.issueNumber ?? ` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/ComicVolumeDetailsView.swift:32` | texto mixto con interpolación | `\(item.issuesDownloaded)/\(item.issueCount)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/DownloadDetailsView.swift:172` | texto mixto con interpolación | `\(item.downloaded.bytesAsFileSizeString()) / \(item.size.bytesAsFileSizeString()) • \(Int(item.progress * 100))%` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/DownloadDetailsView.swift:190` | texto mixto con interpolación | `↓ \(item.downloadSpeed.bytesAsFileSizeString())/s` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/DownloadDetailsView.swift:194` | texto mixto con interpolación | `↑ \(item.uploadSpeed.bytesAsFileSizeString())/s` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/DownloadDetailsView.swift:279` | texto mixto con interpolación | `\(Int(file.progress * 100))%` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/DownloadDetailsView.swift:285` | texto mixto con interpolación | `\(file.downloaded.bytesAsFileSizeString()) / \(file.size.bytesAsFileSizeString())` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/DownloadDetailsView.swift:321` | texto mixto con interpolación | `\(tracker.peers)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/DownloadDetailsView.swift:326` | texto mixto con interpolación | `\(tracker.seeds)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/DownloadDetailsView.swift:331` | texto mixto con interpolación | `\(tracker.leeches)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/DownloadDetailsView.swift:336` | texto mixto con interpolación | `\(tracker.downloaded)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/DownloadDetailsView.swift:366` | texto mixto con interpolación | `\(peer.ip):\(peer.port)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/DownloadDetailsView.swift:373` | texto mixto con interpolación | `↓ \(peer.downloadSpeed.bytesAsFileSizeString())/s  ↑ \(peer.uploadSpeed.bytesAsFileSizeString())/s  •  \(Int(peer.progress * 100))%` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/DownloadQueueItemView.swift:68` | candidato estático traducible | ` • ` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/DownloadQueueItemView.swift:69` | candidato estático traducible | `↓` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/DownloadQueueItemView.swift:74` | candidato estático traducible | ` • ` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/DownloadQueueItemView.swift:75` | candidato estático traducible | `↑` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/DownloadQueueItemView.swift:87` | candidato estático traducible | ` / ` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/DownloadQueueItemView.swift:89` | candidato estático traducible | ` • ` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/DownloadQueueItemView.swift:90` | texto mixto con interpolación | `\(Int(item.progress * 100))%` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/DownloadQueueItemView.swift:100` | texto mixto con interpolación | `ETA: \(item.etaString)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/DownloadQueueItemView.swift:106` | texto mixto con interpolación | ` • \(MR.strings().session_uploaded.localized()): \(sessionUp.bytesAsFileSizeString())` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/DownloadedMediaItemView.swift:126` | texto mixto con interpolación | `Downloaded \(date.format(pattern: ` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/EpisodeRow.swift:113` | texto mixto con interpolación | `\(episode.episodeNumber). ` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/EpisodeRow.swift:123` | texto mixto con interpolación | ` • \(finaleType.resource.localized())` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/EpisodeRow.swift:140` | texto mixto con interpolación | `\(prefix)\(fileSize)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/EpisodeRow.swift:148` | texto mixto con interpolación | `\(prefix)\(dateStr)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/HeaderItemView.swift:35` | dato dinámico/ID/URL | `X-Custom-Header` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/HeaderItemView.swift:51` | candidato estático traducible | `value` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/HeaderItemView.swift:61` | candidato estático traducible | `Restriction` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/HeaderItemView.swift:65` | candidato estático traducible | `Always` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/HeaderItemView.swift:66` | candidato estático traducible | `Remote Only` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/HeaderItemView.swift:67` | candidato estático traducible | `Specific SSIDs` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/InstancePresenceChipsView.swift:48` | texto mixto con interpolación | `• \(statusText)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/MediaFileCard.swift:44` | candidato estático traducible | `Delete` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/MediaInstanceFilterGlassRow.swift:104` | texto mixto con interpolación | `\(count)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/MediaServerSourceChips.swift:62` | texto mixto con interpolación | `• \(statusText)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/MockDetailsView.swift:20` | texto mixto con interpolación | `Status: \(item.statusString)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/PlaybackHistoryCardView.swift:73` | texto mixto con interpolación | `\(percent)%` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/PlaybackHistoryCardView.swift:117` | texto mixto con interpolación | `\(serverName) · \(decisionText)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/PlaybackStreamCardView.swift:170` | texto mixto con interpolación | `-\(formatTimeMs(remainingMs))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/PlaybackStreamCardView.swift:174` | texto mixto con interpolación | `\(progressPercentInt)%` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/ReleaseFilterByPickerMenu.swift:132` | candidato estático traducible | `any` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/ReleaseItemView.swift:45` | texto mixto con interpolación | ` • \(secondLine)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/SearchFilterGlassRow.swift:102` | texto mixto con interpolación | `\(count)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/SeasonsArea.swift:101` | texto mixto con interpolación | `\(fileCount)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/SeasonsArea.swift:102` | texto mixto con interpolación | `+\(activeCount)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/SeasonsArea.swift:105` | texto mixto con interpolación | `/\(season.totalEpisodeCount)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/SeerrRequestCard.swift:183` | texto mixto con interpolación | `\(season.seasonNumber)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/SeriesDetailsView.swift:90` | texto mixto con interpolación | `\(item.episodeFileCount)/\(item.episodeCount)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/Settings/LibraryRow.swift:30` | texto mixto con interpolación | `v\(version)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/Settings/LibraryRow.swift:62` | candidato estático traducible | `Website` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/TracearrMediaAnalyticsComponents.swift:70` | candidato estático traducible | `Time Window` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/TracearrMediaAnalyticsComponents.swift:97` | texto mixto con interpolación | `\(MR.plurals().plays_count.localized(serverStat.plays)) • \(formatMsAsDurationSwift(serverStat.watchTimeMs))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/TracearrMediaAnalyticsComponents.swift:163` | texto mixto con interpolación | `\(MR.plurals().plays_count.localized(watcher.plays)) • \(formatMsAsDurationSwift(watcher.watchTimeMs))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/TracearrMediaAnalyticsComponents.swift:176` | texto mixto con interpolación | `\(pct.intValue)%` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/TrackRow.swift:27` | texto mixto con interpolación | `\(track.absoluteTrackNumber).` |
| iOS SwiftUI | `iosApp/iosApp/Views/Components/TrackRow.swift:42` | candidato estático traducible | `•` |
| iOS SwiftUI | `iosApp/iosApp/Views/Menu/DownloadQueueFilterMenu.swift:162` | texto mixto con interpolación | `\(activeFiltersCount)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/AddEditDownloadClientScreen.swift:262` | texto mixto con interpolación | `http://192.168.1.100:\(viewModel.uiState.selectedType.defaultPort)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/AddEditDownloadClientScreen.swift:280` | candidato estático traducible | `MyHomeWiFi, MyGuestWiFi` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/ArrInstanceDashboard.swift:109` | texto mixto con interpolación | `\(MR.strings().version.localized()): \(current)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/ArrInstanceDashboard.swift:162` | texto mixto con interpolación | `\(Int(disk.usedPercentage * 100))%` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/BackupRestoreViews.swift:61` | texto mixto con interpolación | `\(viewModel.exportState.selectedInstanceIds.count)/\(viewModel.exportState.instances.count)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/BackupRestoreViews.swift:94` | texto mixto con interpolación | `\(viewModel.exportState.selectedDownloadClientIds.count)/\(viewModel.exportState.downloadClients.count)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/BackupRestoreViews.swift:127` | texto mixto con interpolación | `\(viewModel.exportState.selectedCustomWebpageIds.count)/\(viewModel.exportState.customWebpages.count)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/BackupRestoreViews.swift:160` | texto mixto con interpolación | `\(viewModel.exportState.selectedMediaServerIds.count)/\(viewModel.exportState.mediaServers.count)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/BackupRestoreViews.swift:306` | texto mixto con interpolación | `\(viewModel.importState.selectedInstanceIndices.count)/\(backup.instances.count)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/BackupRestoreViews.swift:339` | texto mixto con interpolación | `\(viewModel.importState.selectedDownloadClientIndices.count)/\(backup.downloadClients.count)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/BackupRestoreViews.swift:372` | texto mixto con interpolación | `\(viewModel.importState.selectedCustomWebpageIndices.count)/\(backup.customWebpages.count)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/BackupRestoreViews.swift:405` | texto mixto con interpolación | `\(viewModel.importState.selectedMediaServerIndices.count)/\(backup.mediaServers.count)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/BazarrDetailsScreen.swift:179` | texto mixto con interpolación | `\(episode.episode). ` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/BookDetailsScreen.swift:89` | texto mixto con interpolación | `\(pageCount) pages` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/DevSettingsScreen.swift:31` | candidato estático traducible | `HTTP Logging Level` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/DevSettingsScreen.swift:41` | candidato estático traducible | `Onboarding` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/DevSettingsScreen.swift:47` | candidato estático traducible | `Application Logs` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/DownloadClientDashboard.swift:111` | texto mixto con interpolación | `\(Int(item.progress * 100))%` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/DownloadClientDashboard.swift:120` | texto mixto con interpolación | `\(item.size.bytesAsFileSizeString()) \| \(item.downloadSpeed.bytesAsFileSizeString())/s` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/DownloadClientDashboard.swift:125` | texto mixto con interpolación | `\(MR.strings().session_uploaded.localized()): \(sessionUp.bytesAsFileSizeString())` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/DownloadClientDashboard.swift:130` | texto mixto con interpolación | `\(MR.strings().session_downloaded.localized()): \(sessionDl.bytesAsFileSizeString())` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/DownloadClientDashboard.swift:135` | texto mixto con interpolación | `\(MR.strings().session_uploaded.localized()): \(sessionUp.bytesAsFileSizeString())` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/DownloadClientDashboard.swift:188` | texto mixto con interpolación | `\(MR.strings().version.localized()): \(current)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/DownloadClientDashboard.swift:271` | texto mixto con interpolación | `\(Int(disk.usedPercentage * 100))%` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/EpisodeDetailsScreen.swift:100` | candidato estático traducible | `View Mode` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/InteractiveSearchScreen.swift:133` | texto mixto con interpolación | `\(MR.strings().grab.localized()) (\(MR.strings().advanced.localized()))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/InteractiveSearchScreen.swift:141` | candidato estático traducible | `Copy Title` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Onboarding/InstancesPageView.swift:83` | texto mixto con interpolación | `\(MR.strings().services.localized()) (\(instances.count))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Onboarding/InstancesPageView.swift:122` | texto mixto con interpolación | `\(MR.strings().download_clients.localized()) (\(downloadClients.count))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Onboarding/InstancesPageView.swift:161` | texto mixto con interpolación | `\(MR.strings().media_servers.localized()) (\(mediaServers.count))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Onboarding/NavigationPageView.swift:69` | texto mixto con interpolación | `\(preferences.bottomTabItems.count) / 5` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Onboarding/NavigationPageView.swift:127` | texto mixto con interpolación | `\(idx + 1)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Onboarding/NavigationPageView.swift:209` | texto mixto con interpolación | `\(index + 1)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/SeerrRequestsScreen.swift:147` | texto mixto con interpolación | `\(MR.strings().requests.localized()) (\(count))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/SeerrRequestsScreen.swift:157` | texto mixto con interpolación | `\(MR.strings().issues.localized()) (\(count))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Settings/GenerateQrCodeSheet.swift:90` | texto mixto con interpolación | `\(viewModel.exportState.selectedInstanceIds.count)/\(viewModel.exportState.instances.count)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Settings/GenerateQrCodeSheet.swift:123` | texto mixto con interpolación | `\(viewModel.exportState.selectedDownloadClientIds.count)/\(viewModel.exportState.downloadClients.count)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Settings/GenerateQrCodeSheet.swift:156` | texto mixto con interpolación | `\(viewModel.exportState.selectedCustomWebpageIds.count)/\(viewModel.exportState.customWebpages.count)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Settings/GenerateQrCodeSheet.swift:189` | texto mixto con interpolación | `\(viewModel.exportState.selectedMediaServerIds.count)/\(viewModel.exportState.mediaServers.count)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Settings/IntegrationsSettingsView.swift:101` | texto mixto con interpolación | `\(MR.strings().connected.localized())\(userPart) • \(config.label)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Settings/MediaServerConfigurationSheet.swift:35` | candidato estático traducible | `Connection` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Settings/MediaServerConfigurationSheet.swift:169` | candidato estático traducible | `Authorizing with Plex...` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Settings/MediaServerConfigurationSheet.swift:186` | candidato estático traducible | `Sign in with Plex` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Settings/MediaServerConfigurationSheet.swift:193` | candidato estático traducible | `Server` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Settings/MediaServerConfigurationSheet.swift:211` | candidato estático traducible | `Mode` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Settings/MediaServerConfigurationSheet.swift:215` | candidato estático traducible | `Quick Connect` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Settings/MediaServerConfigurationSheet.swift:216` | candidato estático traducible | `Credentials` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Settings/MediaServerConfigurationSheet.swift:217` | candidato estático traducible | `Manual Token` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Settings/MediaServerConfigurationSheet.swift:224` | candidato estático traducible | `Quick Connect Code` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Settings/MediaServerConfigurationSheet.swift:238` | candidato estático traducible | `Approve this code in your Jellyfin client or web app.` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Settings/MediaServerConfigurationSheet.swift:247` | candidato estático traducible | `Start Quick Connect` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Settings/MediaServerConfigurationSheet.swift:264` | candidato estático traducible | `Log In` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Settings/MediaServerConfigurationSheet.swift:278` | candidato estático traducible | `Mode` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Settings/MediaServerConfigurationSheet.swift:282` | candidato estático traducible | `Credentials` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Settings/MediaServerConfigurationSheet.swift:283` | candidato estático traducible | `Manual Token` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Settings/MediaServerConfigurationSheet.swift:300` | candidato estático traducible | `Log In` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/Settings/ServicesSettingsView.swift:65` | candidato estático traducible | `Add custom webpage` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/SettingsScreen.swift:116` | candidato estático traducible | `Simulate crash` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/SettingsScreen.swift:123` | candidato estático traducible | `Dev settings` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/TabConfigurationScreen.swift:101` | candidato estático traducible | `Drop here` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/TabConfigurationScreen.swift:154` | candidato estático traducible | `Drop here` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/TautulliStatsScreen.swift:131` | texto mixto con interpolación | `\(index + 1)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/TracearrUserScreen.swift:259` | texto mixto con interpolación | `\(genre) (\(genreStat.plays))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/TracearrUsersScreen.swift:148` | texto mixto con interpolación | `\(genreText) (\(genre.plays))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/UnifiedMediaDetailsScreen.swift:255` | candidato estático traducible | `View Mode` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/UnifiedSearchScreen.swift:49` | texto mixto con interpolación | `No \(viewModel.selectedFilter?.displayName ?? ` |
| iOS SwiftUI | `iosApp/iosApp/Views/Screens/UnifiedSearchScreen.swift:51` | candidato estático traducible | `No results match the selected filter.` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sections/AddArtistForm.swift:156` | texto mixto con interpolación | `\(rootFolder.path) (\(rootFolder.freeSpaceString))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sections/AddAudiobookForm.swift:132` | texto mixto con interpolación | `\(rootFolder.path)\(rootFolder.isDefault ? ` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sections/AddAuthorForm.swift:233` | texto mixto con interpolación | `\(rootFolder.path) (\(rootFolder.freeSpaceString))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sections/AddAuthorForm.swift:289` | texto mixto con interpolación | `\(rootFolder.path) (\(rootFolder.freeSpaceString))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sections/AddAuthorForm.swift:378` | texto mixto con interpolación | `\(rootFolder.path) (\(rootFolder.freeSpaceString))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sections/AddComicForm.swift:109` | texto mixto con interpolación | `\(folder.path)\(folder.isDefault ? ` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sections/AddMovieForm.swift:156` | texto mixto con interpolación | `\(rootFolder.path) (\(rootFolder.freeSpaceString))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sections/AddSeriesForm.swift:162` | texto mixto con interpolación | `\(rootFolder.path) (\(rootFolder.freeSpaceString))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sheets/ArrViewCustomizationSheet.swift:61` | candidato estático traducible | `View Type` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sheets/ArrViewCustomizationSheet.swift:211` | candidato estático traducible | `Banner Blur` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sheets/ArrViewCustomizationSheet.swift:241` | candidato estático traducible | `Grid Density` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sheets/ArrViewCustomizationSheet.swift:255` | candidato estático traducible | `Grid Spacing` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sheets/ArrViewCustomizationSheet.swift:274` | candidato estático traducible | `Poster Elevation` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sheets/ArrViewCustomizationSheet.swift:288` | candidato estático traducible | `Poster Radius` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sheets/EditArtistSheet.swift:81` | texto mixto con interpolación | `\(folder.path) (\(folder.freeSpace.bytesAsFileSizeString()))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sheets/EditAudiobookSheet.swift:57` | texto mixto con interpolación | `\(folder.path) (\(folder.freeSpace.bytesAsFileSizeString()))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sheets/EditAuthorSheet.swift:190` | texto mixto con interpolación | `\(folder.path) (\(folder.freeSpace.bytesAsFileSizeString()))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sheets/EditAuthorSheet.swift:281` | texto mixto con interpolación | `\(folder.path) (\(folder.freeSpace.bytesAsFileSizeString()))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sheets/EditAuthorSheet.swift:359` | texto mixto con interpolación | `\(folder.path) (\(folder.freeSpace.bytesAsFileSizeString()))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sheets/EditMovieSheet.swift:81` | texto mixto con interpolación | `\(folder.path) (\(folder.freeSpace.bytesAsFileSizeString()))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sheets/EditPathView.swift:43` | texto mixto con interpolación | `\(folder.path) (\(folder.freeSpace.bytesAsFileSizeString()))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sheets/EditSeriesSheet.swift:85` | texto mixto con interpolación | `\(folder.path) (\(folder.freeSpace.bytesAsFileSizeString()))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sheets/InteractiveImportSheet.swift:254` | texto mixto con interpolación | `\(item.file.sizeLabel) • \(item.file.qualityLabel)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sheets/ManualImportSheet.swift:127` | candidato estático traducible | `•` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sheets/ManualImportSheet.swift:129` | candidato estático traducible | `•` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sheets/MediaRequestOrAddSheet.swift:570` | texto mixto con interpolación | `\(rf.path) (\(rf.freeSpaceString))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sheets/MediaRequestOrAddSheet.swift:632` | texto mixto con interpolación | `\(rf.path) (\(rf.freeSpaceString))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sheets/MediaRequestOrAddSheet.swift:661` | texto mixto con interpolación | `\(rf.path)\(rf.isDefault ? ` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sheets/PlaybackStreamDetailsSheet.swift:198` | texto mixto con interpolación | `-\(formatTimeMs(max(totalMs - currentProgressMs, 0)))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sheets/PlaybackStreamDetailsSheet.swift:202` | texto mixto con interpolación | `\(progressPercentInt)%` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sheets/QueueItemInfoSheet.swift:38` | texto mixto con interpolación | `• \(item.quality.qualityLabel) • \(formatBytes(item.size))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sheets/SelectEpisodeSheet.swift:111` | texto mixto con interpolación | `E\(ep.episodeNumber)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sheets/TracearrStreamDetailsSheet.swift:188` | texto mixto con interpolación | `\(typeLabel)\(yearText)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sheets/TracearrStreamDetailsSheet.swift:213` | texto mixto con interpolación | `\(progressPercent)%` |
| iOS SwiftUI | `iosApp/iosApp/Views/Sheets/TracearrStreamDetailsSheet.swift:301` | texto mixto con interpolación | `· \(sName)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/BazarrTab.swift:228` | texto mixto con interpolación | `\(title) (\(year))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DashboardTab.swift:810` | candidato estático traducible | `No Wake on Lan devices configured` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DashboardTab.swift:976` | texto mixto con interpolación | `\(totalDownloadSpeed.bytesAsFileSizeString())/s` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DashboardTab.swift:1009` | texto mixto con interpolación | `\(clientState.activeDownloadsCount) \(MR.strings().downloads.localized())` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DashboardTab.swift:1026` | texto mixto con interpolación | `↓ \(transfer.downloadSpeed.bytesAsFileSizeString())/s` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DashboardTab.swift:1032` | texto mixto con interpolación | `↑ \(transfer.uploadSpeed.bytesAsFileSizeString())/s` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DashboardTab.swift:1061` | texto mixto con interpolación | `\(Int(download.progress * 100))%` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DashboardTab.swift:1071` | texto mixto con interpolación | `\(download.downloaded.bytesAsFileSizeString()) / \(download.size.bytesAsFileSizeString())` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DashboardTab.swift:1076` | texto mixto con interpolación | `\(download.downloadSpeed.bytesAsFileSizeString())/s` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DashboardTab.swift:1143` | texto mixto con interpolación | `\(instanceName) •` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DashboardTab.swift:1245` | texto mixto con interpolación | `\(sName) •` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DashboardTab.swift:1588` | texto mixto con interpolación | `\(instanceState.totalItems) Items • \(instanceState.sizeOnDisk.bytesAsFileSizeString()) • \(Int(completion * 100))% Downloaded` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DashboardTab.swift:1616` | texto mixto con interpolación | `\(usedSpace.bytesAsFileSizeString()) / \(disk.totalSpace.bytesAsFileSizeString())` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DashboardTab.swift:1622` | texto mixto con interpolación | `\(Int(disk.usedPercentage * 100))% full` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DashboardTab.swift:1683` | texto mixto con interpolación | `\(serviceCards.count)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DashboardTab.swift:2099` | texto mixto con interpolación | `\(season) • \(episode)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DiscoverTab.swift:243` | texto mixto con interpolación | `No \(filterTitle(for: selectedFilter)) Results` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DiscoverTab.swift:245` | candidato estático traducible | `No results match the selected media type filter.` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DiscoverTab.swift:545` | texto mixto con interpolación | `Known for: \(knownFor)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DownloadsTab.swift:364` | texto mixto con interpolación | `\(Int(item.progress * 100))% • \(item.size.bytesAsFileSizeString())` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DownloadsTab.swift:371` | texto mixto con interpolación | `↓ \(item.downloadSpeed.bytesAsFileSizeString())/s` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DownloadsTab.swift:372` | texto mixto con interpolación | `↑ \(item.uploadSpeed.bytesAsFileSizeString())/s` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DownloadsTab.swift:379` | texto mixto con interpolación | `\(MR.strings().ratio.localized()): \(String(format: ` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DownloadsTab.swift:414` | texto mixto con interpolación | `\(group.items.count)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DownloadsTab.swift:465` | texto mixto con interpolación | `\(Int(item.progress * 100))%` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DownloadsTab.swift:471` | texto mixto con interpolación | `\(item.size.bytesAsFileSizeString()) \| \(item.downloadSpeed.bytesAsFileSizeString())/s` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DownloadsTab.swift:476` | texto mixto con interpolación | `↑ \(sessionUp.bytesAsFileSizeString())` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DownloadsTab.swift:644` | texto mixto con interpolación | `↓ \((info?.downloadSpeed ?? 0).bytesAsFileSizeString())/s ↑ \((info?.uploadSpeed ?? 0).bytesAsFileSizeString())/s` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/DownloadsTab.swift:647` | texto mixto con interpolación | `↓ \((info?.downloadSpeed ?? 0).bytesAsFileSizeString())/s` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/LibraryTab.swift:428` | candidato estático traducible | `Select` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/ProwlarrIndexersView.swift:157` | dato dinámico/ID/URL | `RSS` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/ProwlarrSearchView.swift:43` | texto mixto con interpolación | `Send \"\(result.title ?? MR.strings().unknown.localized())\" to your download client?` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/ProwlarrSearchView.swift:186` | candidato estático traducible | `•` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/ProwlarrSearchView.swift:194` | candidato estático traducible | `•` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/ProwlarrSearchView.swift:202` | candidato estático traducible | `•` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/ProwlarrSearchView.swift:206` | texto mixto con interpolación | `\(result.age)d` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/ProwlarrSearchView.swift:217` | texto mixto con interpolación | `\(result.seeders ?? 0)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/ProwlarrSearchView.swift:226` | texto mixto con interpolación | `\(result.leechers ?? 0)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/TracearrTab.swift:380` | texto mixto con interpolación | `-\(formatTimeMs(remainingMs))` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/TracearrTab.swift:393` | texto mixto con interpolación | `\(serverName) · \(location)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/TracearrTab.swift:851` | texto mixto con interpolación | `\(serverName) · \(decisionText)` |
| iOS SwiftUI | `iosApp/iosApp/Views/Tabs/TracearrTab.swift:1065` | texto mixto con interpolación | `\(Int(percent))%` |

## Cobertura pendiente para AM-06

Este cambio conserva el catálogo inglés como base y no añade traducciones españolas parciales. AM-06 debe traducir la interfaz completa, incluidos navegación, ajustes, filtros, calendario, estados, errores, accesibilidad y confirmaciones; después deberá ejecutarse `scripts/validate_localization_catalogs.py` para comprobar claves, placeholders y cantidades plurales.

<!-- Fin del inventario generado -->

## Implementación de la preferencia de idioma en AM-05

La preferencia compartida ofrece Sistema, Español (España) e English y se guarda como `system`, `es-ES` o `en` en DataStore. Los valores ausentes o desconocidos vuelven a Sistema. El idioma de la interfaz se mantiene separado del idioma/región de metadatos y de los perfiles de idioma de los servicios.

Android aplica la preferencia antes de mostrar la interfaz principal y la propaga por `LocalAppLanguage`; el selector está en Ajustes > Interfaz de usuario. iOS espera a leer la preferencia antes de presentar la vista principal; `UiSettingsView` enlaza el selector con `PreferencesViewModel`, que actualiza MOKO y la observación de SwiftUI al guardar.

AM-05 no distribuye un catálogo español incompleto. Por tanto, elegir Español (España) guarda la preferencia y actualiza la interfaz, pero las cadenas siguen usando la base inglesa hasta que AM-06 incorpore y valide el catálogo completo. English siempre apunta al catálogo base `en`; Sistema sigue la configuración del dispositivo.

Las pruebas `AppLanguageTest`, `PreferencesStoreTest.testAppLanguageDefaultsPersistsAndFallsBackForInvalidValues`, `AppLanguageResourcesTest` y `AppLanguageServiceIndependenceTest` cubren el mapeo, la persistencia, los recursos ingleses y la separación de metadatos y perfiles.

`AppLanguageComposeTest` abre los ajustes con `App` y la inyección de dependencias de la aplicación. La prueba parte de un valor guardado, selecciona los tres modos y comprueba la navegación y el tema del formulario. Después lee el idioma y el tema desde otra instancia de DataStore abierta sobre una copia del archivo guardado.

La aceptación de AM-05 se limita a Android. Se conserva la aplicación iOS existente con `testAppLanguageKeepsBasePlaceholdersAndPluralResources` y `AppLanguageUITests` en su esquema. Las pruebas de interfaz están previstas para comprobar el selector SwiftUI con el sistema en español, la navegación, el valor del formulario y la lectura de la selección al relanzar. La ejecución y la validación de iOS quedan diferidas y fuera de la aceptación de AM-05.

Las pruebas Android Robolectric fijan API 35 y resuelven `android-all-instrumented` como dependencia Gradle, la copian al directorio de build local de cada módulo y configuran Robolectric en modo offline para evitar que descargue el SDK durante la ejecución de los tests. La versión del artefacto (`15-robolectric-13954326-i7`) está alineada con Robolectric 4.17.

### Evidencia Android para 6.1

Android CI completó la ejecución de la PR #8 hacia `custom` con head `f5ec618a870ffed3953ba610e7e2677bd61ca86d`. El checkout de CI fue el commit de integración `d0776a329bb6f584fe074f1278d1c363b42003b7`, con las mismas fuentes y configuración Android que ese head. [Ejecución Android CI 49535177603](https://github.com/iacebedoherrera/ArrMatey/actions/runs/49535177603)

| Criterio | Evidencia comprobada |
| --- | --- |
| Matriz Android y APK | Se ejecutaron `:shared:testAndroidHostTest`, `:composeApp:testDebugUnitTest` y `:composeApp:assembleDebug`. El artefacto contiene `composeApp-debug.apk`. |
| Tres modos y pantalla de ajustes | `AppLanguageComposeTest` abrió Ajustes > Interfaz de usuario con el sistema en español, seleccionó Sistema, English y Español (España), y comprobó el selector, la navegación y el tema del formulario. |
| Persistencia | Compose leyó un idioma guardado al iniciar y, tras cambiar la selección, otra instancia de DataStore leyó Español (España) y el tema desde una copia del archivo guardado. `PreferencesStoreTest` verificó el valor por defecto ante claves ausentes o inválidas. |
| Plurales y placeholders | `AppLanguageResourcesTest` comprobó `Version 1.2.3`, `1 episode`, `2 episodes` y la reserva en inglés con el sistema en español o al elegir Español (España) sin catálogo. |
| Regresiones | Los XML JUnit registraron 526 pruebas aprobadas de 526 (503 de `shared`, 18 de `composeApp` y 5 de `networking`). `AppLanguageServiceIndependenceTest` comprobó la separación del idioma y la región de metadatos y de los perfiles de los servicios. Spotless, lint y las siete pruebas de herramientas de localización también pasaron. |

La evidencia de Ajustes en esta ejecución son las aserciones de interfaz de Compose registradas en JUnit durante la sesión. Los artefactos publicados son los informes XML y el APK Debug. [Informes JUnit](https://github.com/iacebedoherrera/ArrMatey/actions/runs/49535177603/artifacts/16878285962) y [APK Debug](https://github.com/iacebedoherrera/ArrMatey/actions/runs/49535177603/artifacts/16878800841)

En la revisión de ese run, la tarea 6.1 seguía pendiente de verificar el escenario de persistencia tras cerrar y volver a abrir Android.

Para cubrir ese escenario se ensayó una prueba de emulador que seleccionaba Español (España), detenía el proceso, verificaba una identidad de proceso distinta y volvía a consultar la selección. Los intentos no aportaron evidencia fiable: el emulador local requería 7372.8 MB para la partición de datos cuando el worktree solo tenía 4225.4 MB disponibles. La integración de emulador se retiró después de la validación manual registrada a continuación.

### Actualización: validación manual en POCO (2026-12-16)

El propietario instaló en su POCO el APK Debug del [run 49852380559](https://github.com/iacebedoherrera/ArrMatey/actions/runs/49852380559), eligió un idioma, cerró la aplicación y la abrió de nuevo. Confirmó que la selección seguía guardada. El build, lint, pruebas Android y APK de ese run pasaron; el runner falló al arrancar el proceso de la app en el emulador, antes de comprobar la interfaz. La prueba física del propietario cubre el requisito de persistencia tras relanzar.

Se retiró la integración de emulador de Android CI y su runner dedicado. Se conservan compilación, lint, pruebas unitarias comunes/Android, validación de catálogos, publicación del APK Debug y `zizmor`.

La interfaz permanece mayoritariamente en inglés al seleccionar Español (España), lo cual es el comportamiento esperado hasta AM-06: AM-05 persiste la preferencia y mantiene un fallback seguro al catálogo base; AM-06 añadirá y validará la traducción integral.
