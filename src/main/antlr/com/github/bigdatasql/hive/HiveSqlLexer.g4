lexer grammar HiveSqlLexer;

// ============================================================
//  Keywords
// ============================================================
KW_ALL          : A L L ;
KW_ALTER        : A L T E R ;
KW_AND          : A N D ;
KW_ARRAY        : A R R A Y ;
KW_AS           : A S ;
KW_ASC          : A S C ;
KW_BETWEEN      : B E T W E E N ;
KW_BIGINT       : B I G I N T ;
KW_BOOLEAN      : B O O L E A N ;
KW_BY           : B Y ;
KW_CASE         : C A S E ;
KW_CAST         : C A S T ;
KW_CLUSTER      : C L U S T E R ;
KW_CLUSTERED    : C L U S T E R E D ;
KW_COALESCE     : C O A L E S C E ;
KW_COLLECTION   : C O L L E C T I O N ;
KW_COLUMN       : C O L U M N ;
KW_COLUMNS      : C O L U M N S ;
KW_COMMENT      : C O M M E N T ;
KW_COMPUTE      : C O M P U T E ;
KW_CONCATENATE  : C O N C A T E N A T E ;
KW_CONSTRAINT   : C O N S T R A I N T ;
KW_CREATE       : C R E A T E ;
KW_CROSS        : C R O S S ;
KW_CUBE         : C U B E ;
KW_CURRENT      : C U R R E N T ;
KW_CURSOR       : C U R S O R ;
KW_DATA         : D A T A ;
KW_DATABASE     : D A T A B A S E ;
KW_DATE         : D A T E ;
KW_DECIMAL      : D E C I M A L ;
KW_DEFAULT      : D E F A U L T ;
KW_DEFERRED     : D E F E R R E D ;
KW_DEFINED      : D E F I N E D ;
KW_DELETE       : D E L E T E ;
KW_DELIMITED    : D E L I M I T E D ;
KW_DEPENDENCY   : D E P E N D E N C Y ;
KW_DESC         : D E S C ;
KW_DESCRIBE     : D E S C R I B E ;
KW_DIRECTORY    : D I R E C T O R Y ;
KW_DISABLE      : D I S A B L E ;
KW_DISTINCT     : D I S T I N C T ;
KW_DISTRIBUTE   : D I S T R I B U T E ;
KW_DOUBLE       : D O U B L E ;
KW_DROP         : D R O P ;
KW_ELSE         : E L S E ;
KW_ENABLE       : E N A B L E ;
KW_END          : E N D ;
KW_ESCAPED      : E S C A P E D ;
KW_EXCEPT       : E X C E P T ;
KW_EXISTS       : E X I S T S ;
KW_EXPLAIN      : E X P L A I N ;
KW_EXPORT       : E X P O R T ;
KW_EXTENDED     : E X T E N D E D ;
KW_EXTERNAL     : E X T E R N A L ;
KW_EXTRACT      : E X T R A C T ;
KW_FALSE        : F A L S E ;
KW_FETCH        : F E T C H ;
KW_FIELDS       : F I E L D S ;
KW_FILE         : F I L E ;
KW_FILEFORMAT   : F I L E F O R M A T ;
KW_FIRST        : F I R S T ;
KW_FLOAT        : F L O A T ;
KW_FOLLOWING    : F O L L O W I N G ;
KW_FOR          : F O R ;
KW_FORMAT       : F O R M A T ;
KW_FORMATTED    : F O R M A T T E D ;
KW_FROM         : F R O M ;
KW_FULL         : F U L L ;
KW_FUNCTION     : F U N C T I O N ;
KW_FUNCTIONS    : F U N C T I O N S ;
KW_GRANT        : G R A N T ;
KW_GROUP        : G R O U P ;
KW_GROUPING     : G R O U P I N G ;
KW_HAVING       : H A V I N G ;
KW_IDXPROPERTIES: I D X P R O P E R T I E S ;
KW_IF           : I F ;
KW_IMPORT       : I M P O R T ;
KW_IN           : I N ;
KW_INDEX        : I N D E X ;
KW_INDEXES      : I N D E X E S ;
KW_INNER        : I N N E R ;
KW_INPATH       : I N P A T H ;
KW_INPUTFORMAT  : I N P U T F O R M A T ;
KW_INSERT       : I N S E R T ;
KW_INT          : I N T ;
KW_INTEGER      : I N T E G E R ;
KW_INTERSECT    : I N T E R S E C T ;
KW_INTO         : I N T O ;
KW_IS           : I S ;
KW_ITEMS        : I T E M S ;
KW_JOIN         : J O I N ;
KW_KEYS         : K E Y S ;
KW_LAST         : L A S T ;
KW_LATERAL      : L A T E R A L ;
KW_LEFT         : L E F T ;
KW_LIKE         : L I K E ;
KW_LIMIT        : L I M I T ;
KW_LINES        : L I N E S ;
KW_LOAD         : L O A D ;
KW_LOCAL        : L O C A L ;
KW_LOCATION     : L O C A T I O N ;
KW_LOCK         : L O C K ;
KW_LOCKS        : L O C K S ;
KW_MAP          : M A P ;
KW_MERGE        : M E R G E ;
KW_MSCK        : M S C K ;
KW_NOT          : N O T | '!' ;
KW_NULL         : N U L L ;
KW_NULLS        : N U L L S ;
KW_OF           : O F ;
KW_OFFSET       : O F F S E T ;
KW_ON           : O N ;
KW_ONLY         : O N L Y ;
KW_OPTION       : O P T I O N ;
KW_OR           : O R ;
KW_ORDER        : O R D E R ;
KW_OUT          : O U T ;
KW_OUTER        : O U T E R ;
KW_OUTPUTFORMAT : O U T P U T F O R M A T ;
KW_OVER         : O V E R ;
KW_OVERWRITE    : O V E R W R I T E ;
KW_PARTITION    : P A R T I T I O N ;
KW_PARTITIONED  : P A R T I T I O N E D ;
KW_PARTITIONS   : P A R T I T I O N S ;
KW_PERCENT      : P E R C E N T ;
KW_PRECEDING    : P R E C E D I N G ;
KW_PRESERVE     : P R E S E R V E ;
KW_PRETTY       : P R E T T Y ;
KW_PROCEDURE    : P R O C E D U R E ;
KW_PURGE        : P U R G E ;
KW_RANGE        : R A N G E ;
KW_READ         : R E A D ;
KW_READS        : R E A D S ;
KW_REBUILD      : R E B U I L D ;
KW_RECORDREADER : R E C O R D R E A D E R ;
KW_RECORDWRITER : R E C O R D W R I T E R ;
KW_REDUCE       : R E D U C E ;
KW_REGEXP       : R E G E X P ;
KW_RENAME       : R E N A M E ;
KW_REPAIR       : R E P A I R ;
KW_REPLACE      : R E P L A C E ;
KW_RESTRICT     : R E S T R I C T ;
KW_REVOKE       : R E V O K E ;
KW_RIGHT        : R I G H T ;
KW_RLIKE        : R L I K E ;
KW_ROLE         : R O L E ;
KW_ROLES        : R O L E S ;
KW_ROLLUP       : R O L L U P ;
KW_ROW          : R O W ;
KW_ROWS         : R O W S ;
KW_SCHEMA       : S C H E M A ;
KW_SELECT       : S E L E C T ;
KW_SEMI         : S E M I ;
KW_SERDE        : S E R D E ;
KW_SERDEPROPERTIES : S E R D E P R O P E R T I E S ;
KW_SET          : S E T ;
KW_SETS         : S E T S ;
KW_SHOW         : S H O W ;
KW_SKEWED       : S K E W E D ;
KW_SMALLINT     : S M A L L I N T ;
KW_SORT         : S O R T ;
KW_SORTED       : S O R T E D ;
KW_STATISTICS   : S T A T I S T I C S ;
KW_STORED       : S T O R E D ;
KW_STREAMTABLE  : S T R E A M T A B L E ;
KW_STRING       : S T R I N G ;
KW_STRUCT       : S T R U C T ;
KW_TABLE        : T A B L E ;
KW_TABLES       : T A B L E S ;
KW_TBLPROPERTIES : T B L P R O P E R T I E S ;
KW_TEMP         : T E M P ;
KW_TEMPORARY    : T E M P O R A R Y ;
KW_TERMINATED   : T E R M I N A T E D ;
KW_THEN         : T H E N ;
KW_TIMESTAMP    : T I M E S T A M P ;
KW_TINYINT      : T I N Y I N T ;
KW_TO           : T O ;
KW_TOUCH        : T O U C H ;
KW_TRANSACTION  : T R A N S A C T I O N ;
KW_TRIGGER      : T R I G G E R ;
KW_TRUE         : T R U E ;
KW_TRUNCATE     : T R U N C A T E ;
KW_UNARCHIVE    : U N A R C H I V E ;
KW_UNBOUNDED    : U N B O U N D E D ;
KW_UNION        : U N I O N ;
KW_UNIONTYPE    : U N I O N T Y P E ;
KW_UNIQUE       : U N I Q U E ;
KW_UNIQUEJOIN   : U N I Q U E J O I N ;
KW_UNLOCK       : U N L O C K ;
KW_UNSET        : U N S E T ;
KW_UNSIGNED     : U N S I G N E D ;
KW_UPDATE       : U P D A T E ;
KW_USE          : U S E ;
KW_USER         : U S E R ;
KW_USING        : U S I N G ;
KW_VALUES       : V A L U E S ;
KW_VALUE_TYPE   : '$' 'V' 'A' 'L' 'U' 'E' ;
KW_VARCHAR      : V A R C H A R ;
KW_VIEW         : V I E W ;
KW_VIEWS        : V I E W S ;
KW_WHEN         : W H E N ;
KW_WHERE        : W H E R E ;
KW_WHILE        : W H I L E ;
KW_WINDOW       : W I N D O W ;
KW_WITH         : W I T H ;

// Hive-specific functions
KW_EXPLODE      : E X P L O D E ;
KW_POSEXPLODE   : P O S E X P L O D E ;
KW_INLINE        : I N L I N E ;
KW_JSON_TUPLE   : J S O N '_' T U P L E ;
KW_PARSE_URL_TUPLE : P A R S E '_' U R L '_' T U P L E ;

// ============================================================
//  Literals
// ============================================================
IntegerLiteral
    : [0-9]+
    ;

BigintLiteral
    : [0-9]+ L
    ;

SmallintLiteral
    : [0-9]+ S
    ;

TinyintLiteral
    : [0-9]+ Y
    ;

DecimalLiteral
    : [0-9]+ ( '.' [0-9]* )? ( [Ee] [+-]? [0-9]+ )?
    | '.' [0-9]+ ( [Ee] [+-]? [0-9]+ )?
    ;

ByteLengthLiteral
    : [0-9]+ ( 'b' | 'B' | 'k' | 'K' | 'm' | 'M' | 'g' | 'G' )
    ;

StringLiteral
    : ( '\'' ( ~'\'' | '\'\'' )* '\'' )+
    | ( '"' ( ~'"' | '""' )* '"' )+
    ;

// ============================================================
//  Identifiers
// ============================================================
Identifier
    : [A-Za-z_] [A-Za-z_0-9]*
    | QuotedIdentifier
    ;

QuotedIdentifier
    : '`' ( ~'`' | '``' )* '`'
    ;

// ============================================================
//  Operators and Punctuation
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
LESSTHANOREQUALTO : '<=' ;
GREATERTHANOREQUALTO : '>=' ;
PLUS        : '+' ;
MINUS       : '-' ;
STAR        : '*' ;
DIVIDE      : '/' ;
MOD         : '%' ;
AMPERSAND   : '&' ;
TILDE       : '~' ;
BITWISEOR   : '|' ;
BITWISEXOR  : '^' ;
QUESTION    : '?' ;
DOLLAR      : '$' ;
ATCHAR      : '@' ;
CONCAT      : '||' ;

// ============================================================
//  Whitespace and Comments
// ============================================================
WS
    : [ \t\r\n]+ -> skip
    ;

LINE_COMMENT
    : '--' ~[\r\n]* -> channel(HIDDEN)
    ;

BLOCK_COMMENT
    : '/*' .*? '*/' -> channel(HIDDEN)
    ;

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
