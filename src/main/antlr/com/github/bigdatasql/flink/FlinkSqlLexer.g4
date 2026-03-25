lexer grammar FlinkSqlLexer;

// ============================================================
//  Flink SQL Keywords (Flink 1.18+ compatible)
// ============================================================
KW_ADD              : A D D ;
KW_AFTER            : A F T E R ;
KW_ALL              : A L L ;
KW_ALTER            : A L T E R ;
KW_ANALYZE          : A N A L Y Z E ;
KW_AND              : A N D ;
KW_ANY              : A N Y ;
KW_ARRAY            : A R R A Y ;
KW_AS               : A S ;
KW_ASC              : A S C ;
KW_AT               : A T ;
KW_BEFORE           : B E F O R E ;
KW_BEGIN            : B E G I N ;
KW_BETWEEN          : B E T W E E N ;
KW_BIGINT           : B I G I N T ;
KW_BINARY           : B I N A R Y ;
KW_BOOLEAN          : B O O L E A N ;
KW_BOTH             : B O T H ;
KW_BY               : B Y ;
KW_BYTES            : B Y T E S ;
KW_CALL             : C A L L ;
KW_CALLED           : C A L L E D ;
KW_CASCADE          : C A S C A D E ;
KW_CASE             : C A S E ;
KW_CAST             : C A S T ;
KW_CATALOG          : C A T A L O G ;
KW_CATALOGS         : C A T A L O G S ;
KW_CHAR             : C H A R ;
KW_CHARACTER        : C H A R A C T E R ;
KW_COLUMNS          : C O L U M N S ;
KW_COMMENT          : C O M M E N T ;
KW_COMMIT           : C O M M I T ;
KW_COMPACT          : C O M P A C T ;
KW_CONSTRAINT       : C O N S T R A I N T ;
KW_CONTAINS         : C O N T A I N S ;
KW_CREATE           : C R E A T E ;
KW_CROSS            : C R O S S ;
KW_CUBE             : C U B E ;
KW_CURRENT          : C U R R E N T ;
KW_CURRENT_DATE     : C U R R E N T '_' D A T E ;
KW_CURRENT_TIME     : C U R R E N T '_' T I M E ;
KW_CURRENT_TIMESTAMP : C U R R E N T '_' T I M E S T A M P ;
KW_CURRENT_WATERMARK : C U R R E N T '_' W A T E R M A R K ;
KW_DATA             : D A T A ;
KW_DATABASE         : D A T A B A S E ;
KW_DATE             : D A T E ;
KW_DECIMAL          : D E C I M A L ;
KW_DEFAULT          : D E F A U L T ;
KW_DEFINE           : D E F I N E ;
KW_DELETE           : D E L E T E ;
KW_DESC             : D E S C ;
KW_DESCRIBE         : D E S C R I B E ;
KW_DISTINCT         : D I S T I N C T ;
KW_DISTRIBUTED      : D I S T R I B U T E D ;
KW_DOUBLE           : D O U B L E ;
KW_DROP             : D R O P ;
KW_ELSE             : E L S E ;
KW_EMIT             : E M I T ;
KW_END              : E N D ;
KW_ENFORCED         : E N F O R C E D ;
KW_ERROR            : E R R O R ;
KW_EXCEPT           : E X C E P T ;
KW_EXEC             : E X E C ;
KW_EXECUTE          : E X E C U T E ;
KW_EXISTS           : E X I S T S ;
KW_EXPLAIN          : E X P L A I N ;
KW_EXTENDED         : E X T E N D E D ;
KW_FALSE            : F A L S E ;
KW_FETCH            : F E T C H ;
KW_FILTER           : F I L T E R ;
KW_FIRST            : F I R S T ;
KW_FLOAT            : F L O A T ;
KW_FOLLOWING        : F O L L O W I N G ;
KW_FOR              : F O R ;
KW_FOREIGN          : F O R E I G N ;
KW_FROM             : F R O M ;
KW_FULL             : F U L L ;
KW_FUNCTION         : F U N C T I O N ;
KW_FUNCTIONS        : F U N C T I O N S ;
KW_GROUP            : G R O U P ;
KW_GROUPING         : G R O U P I N G ;
KW_HAVING           : H A V I N G ;
KW_HOUR             : H O U R ;
KW_IF               : I F ;
KW_IGNORE           : I G N O R E ;
KW_IN               : I N ;
KW_INNER            : I N N E R ;
KW_INPUT            : I N P U T ;
KW_INSERT           : I N S E R T ;
KW_INT              : I N T ;
KW_INTEGER          : I N T E G E R ;
KW_INTERSECT        : I N T E R S E C T ;
KW_INTERVAL         : I N T E R V A L ;
KW_INTO             : I N T O ;
KW_IS               : I S ;
KW_JAR              : J A R ;
KW_JOIN             : J O I N ;
KW_KEY              : K E Y ;
KW_LAST             : L A S T ;
KW_LATERAL          : L A T E R A L ;
KW_LEADING          : L E A D I N G ;
KW_LEFT             : L E F T ;
KW_LIKE             : L I K E ;
KW_LIMIT            : L I M I T ;
KW_LOCAL            : L O C A L ;
KW_MAP              : M A P ;
KW_MATCH            : M A T C H ;
KW_MATCHED          : M A T C H E D ;
KW_MATCHES          : M A T C H E S ;
KW_MATCH_RECOGNIZE  : M A T C H '_' R E C O G N I Z E ;
KW_MERGE            : M E R G E ;
KW_METADATA         : M E T A D A T A ;
KW_MICROSECOND      : M I C R O S E C O N D ;
KW_MILLISECOND      : M I L L I S E C O N D ;
KW_MINUTE           : M I N U T E ;
KW_MONTH            : M O N T H ;
KW_MULTISET         : M U L T I S E T ;
KW_NATURAL          : N A T U R A L ;
KW_NEXT             : N E X T ;
KW_NO               : N O ;
KW_NOT              : N O T ;
KW_NULL             : N U L L ;
KW_NULLS            : N U L L S ;
KW_OF               : O F ;
KW_OFFSET           : O F F S E T ;
KW_ON               : O N ;
KW_ONLY             : O N L Y ;
KW_OPTIONS          : O P T I O N S ;
KW_OR               : O R ;
KW_ORDER            : O R D E R ;
KW_OTHER            : O T H E R ;
KW_OUTER            : O U T E R ;
KW_OUTPUT           : O U T P U T ;
KW_OVER             : O V E R ;
KW_OVERWRITE        : O V E R W R I T E ;
KW_PARTITION        : P A R T I T I O N ;
KW_PARTITIONED      : P A R T I T I O N E D ;
KW_PARTITIONS       : P A R T I T I O N S ;
KW_PATTERN          : P A T T E R N ;
KW_PER              : P E R ;
KW_PERCENT          : P E R C E N T ;
KW_PLAN             : P L A N ;
KW_PRECEDING        : P R E C E D I N G ;
KW_PRIMARY          : P R I M A R Y ;
KW_PRINT            : P R I N T ;
KW_QUARTER          : Q U A R T E R ;
KW_RANGE            : R A N G E ;
KW_REMOVE           : R E M O V E ;
KW_RENAME           : R E N A M E ;
KW_REPLACE          : R E P L A C E ;
KW_RESET            : R E S E T ;
KW_RESTRICT         : R E S T R I C T ;
KW_RIGHT            : R I G H T ;
KW_ROLLUP           : R O L L U P ;
KW_ROW              : R O W ;
KW_ROWS             : R O W S ;
KW_RUNNING          : R U N N I N G ;
KW_SECOND           : S E C O N D ;
KW_SELECT           : S E L E C T ;
KW_SEMI             : S E M I ;
KW_SESSION          : S E S S I O N ;
KW_SET              : S E T ;
KW_SETS             : S E T S ;
KW_SHOW             : S H O W ;
KW_SINK             : S I N K ;
KW_SMALLINT         : S M A L L I N T ;
KW_SOME             : S O M E ;
KW_SOURCE           : S O U R C E ;
KW_START            : S T A R T ;
KW_STEP             : S T E P ;
KW_STOP             : S T O P ;
KW_STRING           : S T R I N G ;
KW_STRUCT           : S T R U C T ;
KW_SYSTEM           : S Y S T E M ;
KW_TABLE            : T A B L E ;
KW_TABLES           : T A B L E S ;
KW_THEN             : T H E N ;
KW_TIME             : T I M E ;
KW_TIMESTAMP        : T I M E S T A M P ;
KW_TIMESTAMP_LTZ    : T I M E S T A M P '_' L T Z ;
KW_TINYINT          : T I N Y I N T ;
KW_TO               : T O ;
KW_TRAILING         : T R A I L I N G ;
KW_TRUE             : T R U E ;
KW_TUMBLE           : T U M B L E ;
KW_UNION            : U N I O N ;
KW_UNIQUE           : U N I Q U E ;
KW_UNKNOWN          : U N K N O W N ;
KW_UNNEST           : U N N E S T ;
KW_UPDATE           : U P D A T E ;
KW_USE              : U S E ;
KW_USING            : U S I N G ;
KW_VALUES           : V A L U E S ;
KW_VARCHAR          : V A R C H A R ;
KW_VARYING          : V A R Y I N G ;
KW_VIEW             : V I E W ;
KW_VIEWS            : V I E W S ;
KW_VIRTUAL          : V I R T U A L ;
KW_WATERMARK        : W A T E R M A R K ;
KW_WEEK             : W E E K ;
KW_WHEN             : W H E N ;
KW_WHERE            : W H E R E ;
KW_WINDOW           : W I N D O W ;
KW_WITH             : W I T H ;
KW_YEAR             : Y E A R ;
KW_ZONE             : Z O N E ;

// ============================================================
//  Literals
// ============================================================
IntegerLiteral  : [0-9]+ ;
LongLiteral     : [0-9]+ L ;
DecimalLiteral  : [0-9]* '.' [0-9]+ ( [Ee] [+-]? [0-9]+ )? ;
DoubleLiteral   : [0-9]+ ( [Ee] [+-]? [0-9]+ ) ;

StringLiteral
    : ( '\'' ( ~'\'' | '\'\'' )* '\'' )+
    | ( '"' ( ~'"' | '""' )* '"' )+
    ;

// ============================================================
//  Identifiers
// ============================================================
Identifier
    : [A-Za-z_$] [A-Za-z_$0-9]*
    | QuotedIdentifier
    ;

QuotedIdentifier : '`' ( ~'`' | '``' )* '`' ;

// ============================================================
//  Operators
// ============================================================
DOT         : '.' ;
COLON       : ':' ;
COMMA       : ',' ;
SEMICOLON   : ';' ;
LPAREN      : '(' ;
RPAREN      : ')' ;
LSQUARE     : '[' ;
RSQUARE     : ']' ;
LCURLY      : '{' ;
RCURLY      : '}' ;
EQUAL       : '=' ;
NOTEQUAL    : '<>' | '!=' ;
LESSTHAN    : '<' ;
GREATERTHAN : '>' ;
LESSTHANOREQUALTO    : '<=' ;
GREATERTHANOREQUALTO : '>=' ;
PLUS        : '+' ;
MINUS       : '-' ;
STAR        : '*' ;
DIVIDE      : '/' ;
MOD         : '%' ;
TILDE       : '~' ;
AMPERSAND   : '&' ;
PIPE        : '|' ;
CONCAT      : '||' ;
HAT         : '^' ;
ARROW       : '->' ;

// ============================================================
//  Whitespace and Comments
// ============================================================
WS           : [ \t\r\n\u000C]+ -> skip ;
LINE_COMMENT : '--' ~[\r\n]* -> channel(HIDDEN) ;
BLOCK_COMMENT: '/*' .*? '*/' -> channel(HIDDEN) ;

// ============================================================
//  Case-insensitive fragments
// ============================================================
fragment A : [aA];
fragment B : [bB];
fragment C : [cC];
fragment D : [dD];
fragment E : [eE];
fragment F : [fF];
fragment G : [gG];
fragment H : [hH];
fragment I : [iI];
fragment J : [jJ];
fragment K : [kK];
fragment L : [lL];
fragment M : [mM];
fragment N : [nN];
fragment O : [oO];
fragment P : [pP];
fragment Q : [qQ];
fragment R : [rR];
fragment S : [sS];
fragment T : [tT];
fragment U : [uU];
fragment V : [vV];
fragment W : [wW];
fragment X : [xX];
fragment Y : [yY];
fragment Z : [zZ];
