package com.yoao.plugin.hl.constant;

/**
 * @program:
 * @description:
 * @author: Mr.tdd
 * @create: 2023-12-19 15:16
 **/
public class TitleConstant {
    private TitleConstant(){

    }
    /**题库缓存key*/

    public static final String RICH_TEXT_ASSET_STATUS_NORMAL = "NORMAL";
    public static final String RICH_TEXT_ASSET_STATUS_TEMP = "TEMP";
    public static final String RICH_TEXT_BIZ_TYPE_TITLE_STEM = "TITLE_STEM";
    public static final String RICH_TEXT_BIZ_TYPE_TITLE_ANALYSIS = "TITLE_ANALYSIS";
    public static final String RICH_TEXT_BIZ_TYPE_TITLE_KERNEL_KEYWORD = "TITLE_KERNEL_KEYWORD";
    public static final String RICH_TEXT_BIZ_TYPE_TITLE_OPTION = "TITLE_OPTION";
    public static final String RICH_TEXT_BIZ_TYPE_TITLE_ANSWER = "TITLE_ANSWER";
    public static final String RICH_TEXT_BIZ_TYPE_TITLE_EXCHANGE = "TITLE_EXCHANGE";

    public static final String TITLE_TARGET_CUSTOMER_COUNT_KEY = "title:target:customer:count";

    public static final String ZH = "#ZH";//小组号
    public static final String XM = "#XM";//学员姓名
    public static final String GS = "#GS";//企业名称
    public static final String HY = "#HY";//所属行业
    public static final String GM = "#GM";//团队人数

    public static final String TITLE_CACHE_CUSTOMER_PAPER_ANSWER = "title:customer:paper:answer:";
    public static final String TITLE_CACHE_PAPER = "title:paper:";
    public static final String TITLE_CACHE_VOTE = "title:vote:";
    public static final String TITLE_CACHE_PAPER_DTL = "title:paper:dtl:";
    public static final String TITLE_CACHE_TITLE_DTL = "title:title:dtl:";
    public static final String TITLE_CACHE_VOTE_DTL = "title:vote:dtl:";
    public static final String TITLE_CACHE_PLAN_DTL = "title:plan:dtl:";
    public static final String TITLE_CACHE_ANSWER_PAPER_DETAIL = "title:answer:paper:detail:";
    public static final String TITLE_CACHE_ANSWER_PAPER_TITLE_ANALYSIS = "title:answer:paper:title:analysis:";
    public static final String TITLE_ENTRANCE_PAPERORVOTE_COUNT = "title:entrance:paperOrVote:count:";
    public static final String TITLE_CACHE_RECOMMEND = "title:paper:recommend";
    public static final String TITLE_CACHE_TAREGT_PUSH = "title:target:push";
    /**
     * 题型
     */
    public static final String TITLE_TYPE = "117029713915878888948638";//父
    public static final String TITLE_TYPE_SINGLE_CHOICE = "117029714144748888897285";//单选题
    public static final String TITLE_TYPE_MORE_CHOICE = "117029714267928888123163";//多选题
    public static final String TITLE_TYPE_ESTIMATE = "117029714415628888653190";//判断题
    public static final String TITLE_TYPE_FILL = "117029714555998888572884";//填空题
    public static final String TITLE_TYPE_QUESTION_AND_ANSWER = "117029714703588888244909";//问答题
    public static final String TITLE_TYPE_VOTE = "117029714830198888302483";//投票题
    public static final String TITLE_TYPE_QUESTION = "117110936675808888170060";//问题

    /**
     * 试卷状态
     */
    public static final String PAPER_STATUS = "117030550864008888410162";//父
    public static final String PAPER_STATUS_DRAFT = "117030551131988888105917";//草稿
    public static final String PAPER_STATUS_RELEASE = "117030551285248888815624";//上架
    public static final String PAPER_STATUS_NO_RELEASE = "117030551427228888473922";//下架
    public static final String PAPER_STATUS_RELEASE_COLLECTING = "117289939654598888084260";//已发布(收集中)

    /**
     * 试卷其他配置
     */
    public static final String PAPER_OTHER_CONFIQURATION = "117050492550428888739879";//父
    public static final String PAPER_OTHER_CONFIQURATION_GET = "117050492726828888221328";//微信和企业微信答题时，要获取昵称、要获取手机号
    public static final String PAPER_OTHER_CONFIQURATION_SUBMIT = "117050492909278888362663";//微信和企业微信答题，只能提交1次

    /**
     * 投票结果
     */
    public static final String VOTE_RESULT = "117103125558098888734717";//父
    public static final String VOTE_RESULT_NO = "117103125744438888210994";//提交后不显示
    public static final String VOTE_RESULT_NUMBER_AND_PROPORTION = "117103125909108888045183";//仅显示人数和占比
    public static final String VOTE_RESULT_NUMBER_AND_PROPORTION_AND_HEAD = "117103126230218888878302";//显示人数、占比和头像

    /**
     * 题库素材内容
     */
    public static final String TITLE_BANK_BANNER_CONTENT_TYPE = "117107406993848888942931";//父
    public static final String TITLE_BANK_BANNER_CONTENT_TYPE_STEM = "117107407186918888178866";//题干
    public static final String TITLE_BANK_BANNER_CONTENT_TYPE_OPTION = "117107407360538888660134";//选项
    public static final String TITLE_BANK_BANNER_CONTENT_TYPE_ANALYSIS = "117107407484438888148748";//解析
    public static final String TITLE_BANK_BANNER_CONTENT_TYPE_ANSWER = "117140146821948888389274";//答案
    public static final String TITLE_BANK_BANNER_CONTENT_TYPE_PLAN_TASK_SUB = "117129044801678888028070";//打卡心得
    public static final String TITLE_BANK_BANNER_CONTENT_TYPE_CUSTOMER_ANSWER = "117340590764288888220488";//客户答案
    public static final String TITLE_BANK_BANNER_CONTENT_TYPE_CUSTOMER_TARGET_TASK = "117589508441998888523541";//客户目标分解子任务
    public static final String TITLE_BANK_BANNER_CONTENT_TYPE_SURVEY_VOTE = "117787281916278888983264";//调研问卷-附件
    public static final String TITLE_BANK_BANNER_CONTENT_TYPE_SURVEY_VOTE_CUSTOMER = "117811848725048888312264";//调研问卷-客户上传

    /**
     * 学员问题跟踪
     */
    public static final String QUESTION_TRACKING_STATUS = "117120278256588888553274";//父
    public static final String QUESTION_TRACKING_STATUS_NOT_START = "117120278453778888481911";//未开始
    public static final String QUESTION_TRACKING_STATUS_GOING = "117120278583358888264640";//解决中
    public static final String QUESTION_TRACKING_STATUS_END = "117120278749448888832277";//已完成

    /**
     * 学员执行计划任务状态
     */
    public static final String CUSTOMER_EXECUTION_PLAN_STATUS= "117128274761828888656331";//父
    public static final String CUSTOMER_EXECUTION_PLAN_STATUS_NO_START = "117128274981318888193765";//未开始
    public static final String CUSTOMER_EXECUTION_PLAN_STATUS_GOING = "117128275140648888224443";//解决中
    public static final String CUSTOMER_EXECUTION_PLAN_STATUS_END = "117128275271418888438761";//已完成
    public static final String CUSTOMER_EXECUTION_PLAN_STATUS_OVERtIME = "117128275439028888820240";//超时未完成

    /**
     * 执行计划任务关联类型
     */
    public static final String EXECUTION_PLAN_TASK_RELEVANCE_TYPE= "117241388026158888999898";//父
    public static final String EXECUTION_PLAN_TASK_RELEVANCE_TYPE_NO= "117241388161588888142687";//不关联
    public static final String EXECUTION_PLAN_TASK_RELEVANCE_TYPE_ONLINE= "117241388309738888232155";//线上课程
    public static final String EXECUTION_PLAN_TASK_RELEVANCE_TYPE_OFFLINE= "117241388410048888736383";//线下课程
    public static final String EXECUTION_PLAN_TASK_RELEVANCE_TYPE_OFFLINE_LESSON= "117262079182418888490051";//线下课期
    public static final String EXECUTION_PLAN_TASK_RELEVANCE_TYPE_LIVE= "117248324101478888310466";//直播
    public static final String EXECUTION_PLAN_TASK_RELEVANCE_TYPE_PERSONAL_DATA= "117624209171728888476093";//个人资料
    public static final String EXECUTION_PLAN_TASK_RELEVANCE_TYPE_ENTERPRISE_COACHING= "117821090678108888116578";//入企辅导

    /**
     * 线下课期开课时间
     */
    public static final String OFFLINE_LESSON_START_DATE_TYPE= "117260385631098888426712";//父
    public static final String OFFLINE_LESSON_START_DATE_TYPE_BEFORE= "117260385815398888813540";//未开课
    public static final String OFFLINE_LESSON_START_DATE_TYPE_ING= "117260385974858888659282";//开课中
    public static final String OFFLINE_LESSON_START_DATE_TYPE_LATER= "117260386099848888210699";//已结课

    /**
     * 题库关联课程模块
     */
    public static final String TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE= "117260403689038888565930";//父
    public static final String TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_PAPER= "117260403809708888381830";//试卷
    public static final String TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_VOTE= "117260403937458888733679";//问卷
    public static final String TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_PLAN_TASK= "117260404050498888025123";//计划任务
    public static final String TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_QUESTION_TRACKING= "117267384489118888179966";//问题追踪
    public static final String TITLE_BLANK_RELEVANCE_OFFLESSON_MODULE_SURVEY_VOTE= "117821950729738888053498";//调研问卷

    /**
     * 线上课程音视频测试节点
     */
    public static final String ONLINE_STUDY_VIDEO_TEST_NODE_TYPE= "117262211810708888296913";//父
    public static final String ONLINE_STUDY_VIDEO_TEST_NODE_TYPE_START= "117262211967748888208386";//视频开始
    public static final String ONLINE_STUDY_VIDEO_TEST_NODE_TYPE_ING= "117262212103848888296428";//视频中间
    public static final String ONLINE_STUDY_VIDEO_TEST_NODE_TYPE_END= "117262212248788888679257";//视频结束

    /**
     * 推荐学习类型
     */
    public static final String TITLE_BLANK_PAPER_RECOMMEND_STUDY_TYPE= "117350896937758888916646";//父
    public static final String TITLE_BLANK_PAPER_RECOMMEND_STUDY_TYPE_ONLINE= "117350897059718888348520";//线上课程
    public static final String TITLE_BLANK_PAPER_RECOMMEND_STUDY_TYPE_OFFLINE= "117350897141688888789585";//线下课程
    public static final String TITLE_BLANK_PAPER_RECOMMEND_STUDY_TYPE_PRODUCT= "117350897210668888762785";//商品
    public static final String TITLE_BLANK_PAPER_RECOMMEND_STUDY_TYPE_WITNESS= "117350897326828888759383";//学员见证


    /**
     * 点评列类型
     */
    public static final String TITLE_BLANK_PAPER_TEST_COMMENT_LIST_TYPE= "117351918752918888568722";//父
    public static final String TITLE_BLANK_PAPER_TEST_COMMENT_LIST_TYPE_NO= "117351918900038888489081";//未开课
    public static final String TITLE_BLANK_PAPER_TEST_COMMENT_LIST_TYPE_ING= "117351919009068888370169";//上课中
    public static final String TITLE_BLANK_PAPER_TEST_COMMENT_LIST_TYPE_END= "117351919124118888320401";//已结课

    /**
     * 推荐学习位置
     */
    public static final String TITLE_BLANK_PAPER_RECOMMEND_STUDY_SITE= "117390060226878888120858";//父
    public static final String TITLE_BLANK_PAPER_RECOMMEND_STUDY_SITE_TITLE= "117390061732608888533839";//题目
    public static final String TITLE_BLANK_PAPER_RECOMMEND_STUDY_SITE_PAPER= "117390061846668888859169";//试卷

    /**
     * 推荐学习方式
     */
    public static final String TITLE_BLANK_PAPER_RECOMMEND_STUDY_WAY= "117390063043368888068874";//父
    public static final String TITLE_BLANK_PAPER_RECOMMEND_STUDY_WAY_HAND= "117390063190268888869626";//手动关联
    public static final String TITLE_BLANK_PAPER_RECOMMEND_STUDY_WAY_SMART= "117390064254458888872461";//智能关联

    /**
     * 关联推荐学习
     */
    public static final String TITLE_BLANK_PAPER_RECOMMEND_STUDY_RELEVANCE= "117391497960138888944938";//父
    public static final String TITLE_BLANK_PAPER_RECOMMEND_STUDY_RELEVANCE_NO= "117391498088278888326613";//不关联
    public static final String TITLE_BLANK_PAPER_RECOMMEND_STUDY_RELEVANCE_TITLE= "117391498218228888822985";//使用题目上的关联
    public static final String TITLE_BLANK_PAPER_RECOMMEND_STUDY_RELEVANCE_PAPER= "117391498326878888857892";//使用试卷上的关联


    /**
     * 题库推送方式
     */
    public static final String TITLE_BLANK_BACKGROUND_PUSH_TYPE= "117440141402528888531405";//父
    public static final String TITLE_BLANK_BACKGROUND_PUSH_TYPE_IDENTITY= "117440141951188888604534";//按照身份推送
    public static final String TITLE_BLANK_BACKGROUND_PUSH_TYPE_POSITION= "117440142211988888070602";//按照公司职位推送
    public static final String TITLE_BLANK_BACKGROUND_PUSH_TYPE_EMPLOYEE_CODE= "117440142542138888616501";//按照员工工号推送
    public static final String TITLE_BLANK_BACKGROUND_PUSH_TYPE_CUSTOMER_USER_ID= "117440142748358888391403";//按照客户ID推送

    /**
     * 推送消息类型
     */
    public static final String TITLE_BLANK_PUSH_MESSAGE_TYPE= "117504132392938888198271";//父
    public static final String TITLE_BLANK_PUSH_MESSAGE_TYPE_SUBMIT= "117504132629818888819084";//提交作业
    public static final String TITLE_BLANK_PUSH_MESSAGE_TYPE_COMMENT= "117504132726848888461309";//评论
    public static final String TITLE_BLANK_PUSH_MESSAGE_TYPE_EXCELLENT= "117504132849308888426839";//优秀作业
    public static final String TITLE_BLANK_PUSH_MESSAGE_TYPE_NOT_CAN= "117504132956908888416005";//我不会

    /**
     * 填空题类型
     */
    public static final String TITLE_BLANK_FILL_TYPE= "117540117440718888379703";//父
    public static final String TITLE_BLANK_FILL_TYPE_ORDINARY= "117540117573228888612409";//常规填空题
    public static final String TITLE_BLANK_FILL_TYPE_EXCHANGE= "117540117699468888905520";//互换填空题

    /**
     * 目标分解关联类型
     */
    public static final String TITLE_BLANK_TARGET_RELEVANCE_TYPE = "117587994527098888522372";//父
    public static final String TITLE_BLANK_TARGET_RELEVANCE_TYPE_MALL = "117587995328298888919022";//商城商品
    public static final String TITLE_BLANK_TARGET_RELEVANCE_TYPE_ONLINE = "117587996377688888596970";//线上课程
    public static final String TITLE_BLANK_TARGET_RELEVANCE_TYPE_OFFLINE = "117587996496068888079784";//线下课程
    public static final String TITLE_BLANK_TARGET_RELEVANCE_TYPE_TARGET = "117587996615018888559605";//目标
    public static final String TITLE_BLANK_TARGET_RELEVANCE_TYPE_TOOL = "117587996865018888108741";//工具

    /**
     * 内容显示类型
     */
    public static final String TITLE_BLANK_TARGET_CONTENT_SHOW_TYPE = "117588048370678888654490";//父
    public static final String TITLE_BLANK_TARGET_CONTENT_SHOW_TYPE_NO_PAGE = "117588048541838888261871";//不分页
    public static final String TITLE_BLANK_TARGET_CONTENT_SHOW_TYPE_MODULE_PAGE = "117588048660508888347406";//按模块分页

    /**
     * 目标分解子任务状态
     */
    public static final String TITLE_BLANK_TARGET_TASK_STATUS_TYPE = "117600823118048888135008";//父
    public static final String TITLE_BLANK_TARGET_TASK_STATUS_TYPE_NO_ACTIVATE = "117600823274708888260482";//未激活
    public static final String TITLE_BLANK_TARGET_TASK_STATUS_TYPE_NO_BEGIN = "117600823407288888014995";//未开始
    public static final String TITLE_BLANK_TARGET_TASK_STATUS_TYPE_ING = "117600823507378888444469";//进行中
    public static final String TITLE_BLANK_TARGET_TASK_STATUS_TYPE_FINISH = "117600823605058888718143";//完成
    public static final String TITLE_BLANK_TARGET_TASK_STATUS_TYPE_NO_FINISH = "117600852330098888726823";//未完成

    /**
     * 目标状态
     */
    public static final String TARGET_STATUS = "117605199235618888763996";//父
    public static final String TARGET_STATUS_DRAFT = "117605199411938888765198";//草稿
    public static final String TARGET_STATUS_RELEASE = "117605199542148888340898";//上架
    public static final String TARGET_STATUS_NO_RELEASE = "117605199644818888958121";//下架

    /**
     * 题库推送内容
     */
    public static final String TITLE_PUSH_CONTENT_TYPE = "117653294638868888770800";//父
    public static final String TITLE_PUSH_CONTENT_TYPE_COURSE_WORK = "117653295104878888946129";//课程作业
    public static final String TITLE_PUSH_CONTENT_TYPE_NO_COURSE_WORK = "117653295168148888280744";//非课程作业

    /**
     * 题目显示类型
     */
    public static final String TITLE_SHOW_TYPE = "117787441574758888746972";//父
    public static final String TITLE_SHOW_TYPE_NO_PAGE = "117787441738648888710329";//不分页
    public static final String TITLE_SHOW_TYPE_ONE_PAGE = "117787441898768888932665";//一题一页
    public static final String TITLE_SHOW_TYPE_SELF_PAGE = "117787442006018888149708";//自主分页

    /**
     * 结果显示内容
     */
    public static final String TITLE_RESULT_CONTENT_TYPE = "117787444573948888774489";//父
    public static final String TITLE_RESULT_CONTENT_TYPE_NUMBER = "117787444788108888801845";//人数
    public static final String TITLE_RESULT_CONTENT_TYPE_RATIO = "117787444904988888555256";//占比
    public static final String TITLE_RESULT_CONTENT_TYPE_HEAD = "117787444996428888014498";//头像

    /**
     * 核算类型
     */
    public static final String ACCOUNT_TYPE = "117787449180218888707161";//父
    public static final String ACCOUNT_TYPE_SINGLE = "117787449337098888880147";//单选
    public static final String ACCOUNT_TYPE_MULTIPLE = "117787449480088888611920";//多选
    public static final String ACCOUNT_TYPE_RIGHT_SINGLE = "117787449580708888310531";//正计分单选
    public static final String ACCOUNT_TYPE_RIGHT_MULTIPLE = "117787449686028888540194";//正计分多选
    public static final String ACCOUNT_TYPE_WRONG_SINGLE = "117787449864468888402491";//负计分单选
    public static final String ACCOUNT_TYPE_WRONG_MULTIPLE = "117787449985738888519505";//负计分多选

    /**
     * 文本行类型
     */
    public static final String TEXT_LINE_TYPE = "117787471987278888648128";//父
    public static final String TEXT_LINE_TYPE_SINGLE = "117787472175858888049471";//单行文本
    public static final String TEXT_LINE_TYPE_MULTIPLE = "117787472420758888491677";//多行文本


    /**
     * 答题方式
     */
    public static final String ANSWER_WAY = "117787477424468888963113";//父
    public static final String ANSWER_WAY_IMAGE = "117787477581108888762128";//图片
    public static final String ANSWER_WAY_VOICE = "117787477716788888506521";//语音
    public static final String ANSWER_WAY_ATTACHMENT = "117787477817618888498457";//附件
    public static final String ANSWER_WAY_AI = "117787477926208888655328";//AI处理


    /**
     * 报告推送
     */
    public static final String REPORT_PUSH_TYPE = "117787480747348888551198";//父
    public static final String REPORT_PUSH_TYPE_APP_MESSAGE = "117787481012648888663163";//App消息+站内信(客户)
    public static final String REPORT_PUSH_TYPE_WECHAT = "117787481149448888299323";//微信公众号(客户)
    public static final String REPORT_PUSH_TYPE_CORP_WECHAT = "117787481261618888304353";//企业微信(共创归属)

    /**
     * 归属分组
     */
    public static final String BELONG_GROUP_TYPE = "117811386638208888622115";//父
    public static final String BELONG_GROUP_TYPE_PROMOTION = "117811387451628888675780";//公共英语
    public static final String BELONG_GROUP_TYPE_COURSE_WORK = "117811387607238888138136";//高等数学
    public static final String BELONG_GROUP_TYPE_SMALL_EAGLE = "117811387703718888772479";//管理学
    public static final String BELONG_GROUP_TYPE_ENTERPRISE_TEST = "117811387787918888686830";//教育学心理学
    public static final String BELONG_GROUP_TYPE_PHYSIOLOGY = "17927172496390001355069";//生理病理解剖学
    public static final String BELONG_GROUP_TYPE_CHINESE = "17927172881310001566001";//大学语文
    public static final String BELONG_GROUP_TYPE_ART = "17927173302430001792242";//美术
    public static final String BELONG_GROUP_TYPE_ENGLISH = "17927173648390001973581";//专业英语
    public static final String BELONG_GROUP_TYPE_NO_GROUP = "117811387901558888767994";//无分组


    /**
     * 考试类型
     */
    public static final String TEST_TYPE = "117811526947318888575619";//父
    public static final String TEST_TYPE_FORMAL = "117811527120808888532745";//正式考试
    public static final String TEST_TYPE_STUDY_PAPER = "117811527244148888209615";//刷题试卷


    /**
     * 选题方式
     */
    public static final String CHOOSE_TITLE_TYPE = "117811528032908888024119";//父
    public static final String CHOOSE_TITLE_TYPE_FIXED = "117811528165788888245054";//固定选题
    public static final String CHOOSE_TITLE_TYPE_RANDOM = "117811528269778888327675";//随机抽题

    /**
     * 文件类型 父：115990981956848888665862
     */
    public static final String FILE_TYPE = "115990981956848888665862";//父
    public static final String FILE_TYPE_VIDEO = "115990982087448888153025";//视频
    public static final String FILE_TYPE_IMG = "115990982201608888708462";//图片
    public static final String FILE_TYPE_AUDIO = "1202103251635398888993946";//音频
    public static final String FILE_TYPE_APPENDICULAR = "117811819336388888819734";//附件
    public static final String FILE_TYPE_TEXT = "117816202585758888547614";//纯文字

    /**
     * 小程序类目 父：17915474775940001857890
     */
    public static final String MINI_CATEGORY = "17915474775940001857890 ";//父
    public static final String MINI_CATEGORY_IN_SCHOOL_EVALUATION = "17915476730940001214334 ";//入学测评
    public static final String MINI_CATEGORY_DAILY_STUDY = "17915477202100001389647 ";//日常刷题
    public static final String MINI_CATEGORY_SURVEY_INVESTIGATION = "17915477487090001697511 ";//问卷调查
}
