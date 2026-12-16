package com.gomdev.gomPhotoViewer;

/**
 * Created by gomdev on 15. 5. 18..
 */
public class PhotoViewerConfig {
    static final boolean DEBUG = true;
    static final String TAG = "gomdev";

    static final int CACHE_SIZE_IN_KB = 1024 * 15;

    public static final String DETAIL_VIEW_POSITION = "detail_view_position";

    // 500px 때 저장한 카테고리 · 피처(Pixabay 에 없는 값)를 다시 읽지 않도록 이름을 바꿨다.
    static final String PREF_NAME = "pixabay";
    static final String PREF_VERSION_NAME = "version_name";
    static final String PREF_FEATURES = "features";
    static final String PREF_IMAGE_SIZE = "image_size";
    static final String PREF_RPP = "rpp";
    static final String PREF_ONLY = "only";
    static final String PREF_CONSUMER_KEY = "consumer_key";


    // 500px API(v1)가 닫혀 Pixabay 를 쓴다. 키는 local.properties 의 pixabay.apiKey 로 넣는다.
    static final String HOST = "https://pixabay.com/api/";
    static final int NUM_OF_ITEMS_IN_PAGE = 50;

    static final int MAX_NUM_OF_CONTAINER = 1000;

    // image properties
    static final String FEATURES = "feature";
    // Pixabay 의 정렬(order=popular|latest)과 에디터 추천(editors_choice=true). strings.xml 의 feature 와 같은 순서다.
    static final String FEATURES_POPULAR = "popular";
    static final String FEATURES_EDITORS_CHOICE = "editors_choice";
    static final String FEATURES_LATEST = "latest";

    enum Feature {
        POPULAR(0),
        EDITORS_CHOICE(1),
        LATEST(2);

        private int mIndex = 0;

        Feature(int index) {
            mIndex = index;
        }

        int getIndex() {
            return mIndex;
        }
    }

    static final String PAGE = "page";

    static final String PER_PAGE = "per_page";

    static final String CATEGORY = "category";

    static final String ORDER = "order";

    static final String RPP = "rpp";

    static final String IMAGE_SIZES = "image_size[]";


    // CROP
    static final String IMAGE_SIZE_1 = "1";
    static final String IMAGE_SIZE_2 = "2";
    static final String IMAGE_SIZE_3 = "3";
    static final String IMAGE_SIZE_100 = "100";
    static final String IMAGE_SIZE_200 = "200";
    static final String IMAGE_SIZE_440 = "440";
    static final String IMAGE_SIZE_600 = "600";

    // UNCROP
    static final String IMAGE_SIZE_4 = "4";
    static final String IMAGE_SIZE_5 = "5";
    static final String IMAGE_SIZE_20 = "20";
    static final String IMAGE_SIZE_21 = "21";
    static final String IMAGE_SIZE_30 = "30";
    static final String IMAGE_SIZE_1080 = "1080";
    static final String IMAGE_SIZE_1600 = "1600";
    static final String IMAGE_SIZE_2048 = "2048";

    static final String DEFAULT_IMAGE_SIZE = IMAGE_SIZE_1600;

    // Pixabay 이미지 크기. 목록은 webformatURL 의 _640 을 _340 으로 바꿔 받고,
    // 상세는 largeImageURL(긴 변 1280)을 받는다.
    static final int THUMBNAIL_SIZE = 340;
    static final int LARGE_IMAGE_SIZE = 1280;

    static final String ONLY = "only";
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
    enum Category {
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
        MUSIC(19);

        private int mIndex = 0;

        Category(int index) {
            mIndex = index;
        }

        int getIndex() {
            return mIndex;
        }
    }

    ;

    static final String CONSUMER_KEY = "consumer_key";
}
