package com.gomdev.gomPhotoViewer

/**
 * Created by gomdev on 15. 5. 18..
 */
object PhotoViewerConfig {
    const val DEBUG = true
    const val TAG = "gomdev"

    const val CACHE_SIZE_IN_KB = 1024 * 15

    const val DETAIL_VIEW_POSITION = "detail_view_position"

    // 500px 때 저장한 카테고리 · 피처(Pixabay 에 없는 값)를 다시 읽지 않도록 이름을 바꿨다.
    const val PREF_NAME = "pixabay"
    const val PREF_VERSION_NAME = "version_name"
    const val PREF_FEATURES = "features"
    const val PREF_IMAGE_SIZE = "image_size"
    const val PREF_RPP = "rpp"
    const val PREF_ONLY = "only"
    const val PREF_CONSUMER_KEY = "consumer_key"


    // 500px API(v1)가 닫혀 Pixabay 를 쓴다. 키는 local.properties 의 pixabay.apiKey 로 넣는다.
    const val HOST = "https://pixabay.com/api/"
    const val NUM_OF_ITEMS_IN_PAGE = 50

    const val MAX_NUM_OF_CONTAINER = 1000

    // image properties
    const val FEATURES = "feature"
    // Pixabay 의 정렬(order=popular|latest)과 에디터 추천(editors_choice=true). strings.xml 의 feature 와 같은 순서다.
    const val FEATURES_POPULAR = "popular"
    const val FEATURES_EDITORS_CHOICE = "editors_choice"
    const val FEATURES_LATEST = "latest"

    enum class Feature(val index: Int) {
        POPULAR(0),
        EDITORS_CHOICE(1),
        LATEST(2)
    }

    const val PAGE = "page"

    const val PER_PAGE = "per_page"

    const val CATEGORY = "category"

    const val ORDER = "order"

    const val RPP = "rpp"

    const val IMAGE_SIZES = "image_size[]"


    // CROP
    const val IMAGE_SIZE_1 = "1"
    const val IMAGE_SIZE_2 = "2"
    const val IMAGE_SIZE_3 = "3"
    const val IMAGE_SIZE_100 = "100"
    const val IMAGE_SIZE_200 = "200"
    const val IMAGE_SIZE_440 = "440"
    const val IMAGE_SIZE_600 = "600"

    // UNCROP
    const val IMAGE_SIZE_4 = "4"
    const val IMAGE_SIZE_5 = "5"
    const val IMAGE_SIZE_20 = "20"
    const val IMAGE_SIZE_21 = "21"
    const val IMAGE_SIZE_30 = "30"
    const val IMAGE_SIZE_1080 = "1080"
    const val IMAGE_SIZE_1600 = "1600"
    const val IMAGE_SIZE_2048 = "2048"

    const val DEFAULT_IMAGE_SIZE = IMAGE_SIZE_1600

    // Pixabay 이미지 크기. 목록은 webformatURL 의 _640 을 _340 으로 바꿔 받고,
    // 상세는 largeImageURL(긴 변 1280)을 받는다.
    const val THUMBNAIL_SIZE = 340
    const val LARGE_IMAGE_SIZE = 1280

    const val ONLY = "only"
//    static final String ONLY_UNCATEGORIZED = "Uncategorized";
//    static final String ONLY_ABSTRACT = "Abstract";
//    static final String ONLY_ANIMALS = "Animals";
//    static final String ONLY_BLACK_AND_WHITE = "Black%20and%20White";
//    static final String ONLY_CELEBRITIES = "Celebrities";
//    static final String ONLY_CITY_AND_ARCHTECTURE = "City%20and%20Architecture";
//    static final String ONLY_COMMERCIAL = "Commercial";
//    static final String ONLY_CONCERT = "Concert";
//    static final String ONLY_FAMILY = "Family";
//    static final String ONLY_FASHION = "Fashion";
//    static final String ONLY_FILM = "Film";
//    static final String ONLY_FINE_ART = "Fine%20Art";
//    static final String ONLY_FOOD = "Food";
//    static final String ONLY_JOURNALISM = "Journalism";
//    static final String ONLY_LANDSCAPES = "Landscapes";
//    static final String ONLY_MACRO = "Macro";
//    static final String ONLY_NATURE = "Nature";
//    static final String ONLY_NUDE = "Nude";
//    static final String ONLY_PEOPLE = "People";
//    static final String ONLY_PERFORMAING_ART = "Performing%20Arts";
//    static final String ONLY_SPORT = "Sport";
//    static final String ONLY_STILL_LIFE = "Still%20Life";
//    static final String ONLY_STREET = "Street";
//    static final String ONLY_TRANSPORTATION = "Transportation";
//    static final String ONLY_TRAVEL = "Travel";
//    static final String ONLY_UNDERWATER = "Underwater";
//    static final String ONLY_URBAN_EXPLORATION = "Urban%20Exploration";
//    static final String ONLY_WEDDING = "Wedding";

    // Pixabay 카테고리. strings.xml 의 category 와 같은 순서다.
    enum class Category(val index: Int) {
        BACKGROUNDS(0),
        FASHION(1),
        NATURE(2),
        SCIENCE(3),
        EDUCATION(4),
        FEELINGS(5),
        HEALTH(6),
        PEOPLE(7),
        RELIGION(8),
        PLACES(9),
        ANIMALS(10),
        INDUSTRY(11),
        COMPUTER(12),
        FOOD(13),
        SPORTS(14),
        TRANSPORTATION(15),
        TRAVEL(16),
        BUILDINGS(17),
        BUSINESS(18),
        MUSIC(19)
    }

    const val CONSUMER_KEY = "consumer_key"
}
