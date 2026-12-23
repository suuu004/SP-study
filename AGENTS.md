# Java 코드 컨벤션 (AI 작업 지침)

Java 코드를 작성하거나 수정할 때 아래 규칙을 따른다.
기준: google-java-format AOSP 스타일 + 네이버 캠퍼스 핵데이 Java 코딩 컨벤션(네이밍, 선언).

## 작업 절차

- 코드를 수정한 뒤 `./gradlew spotlessApply`를 실행한다.
- 완료 전에 `./gradlew build`가 통과하는지 확인한다.
- `naver-intellij-formatter.xml`은 폐기된 포매터이므로 쓰지 않는다.
- 요청받은 범위 밖의 코드는 고치지 않는다.

## 네이밍

| 대상 | 규칙 | 예시 |
| --- | --- | --- |
| 패키지 | 소문자만, `_` 금지 | `org.sopt.post` |
| 클래스 | UpperCamelCase, 명사 | `PostService` |
| 인터페이스 | UpperCamelCase, 명사 또는 형용사 | `PostRepository`, `Readable` |
| 메서드 | lowerCamelCase, 동사로 시작 | `createPost()` |
| 변수, 파라미터 | lowerCamelCase | `memberId` |
| 상수(`static final`) | 대문자와 `_` | `MAX_TITLE_LENGTH` |
| 테스트 클래스 | `Test`로 끝남 | `PostServiceTest` |

- 식별자는 영문, 숫자, `_`만 사용한다. `_`는 상수에만 쓴다(테스트 메서드명은 예외).
- 한글 발음 표기 금지: `gesigeul` 대신 `post`.
- 약어는 첫 글자만 대문자: `HttpApiUrl`.
- 메서드 범위 이상의 변수는 1글자 이름 금지(반복문 인덱스, 람다 파라미터는 허용).

## 선언

- 파일당 최상위 클래스 하나.
- 한 줄에 문장 하나, 선언문 하나에 변수 하나.
- 배열 대괄호는 타입 뒤: `String[] names`.
- `long` 리터럴은 대문자 `L`: `0L`.
- 제한자 순서: `public protected private abstract static final transient volatile synchronized native strictfp`.
- 클래스와 메서드의 어노테이션 뒤에서는 줄바꿈. 필드는 인자 없는 어노테이션만 같은 줄 허용: `@Id private Long id;`.

## 형식

- 스페이스 4칸 들여쓰기(탭 금지), 줄바꿈 후 추가 들여쓰기 8칸.
- 한 줄 최대 100자. 넘을 때만 줄바꿈(`package`, `import`는 예외).
- 긴 파라미터/인자는 전부 다음 줄로 넘기고, 그래도 길면 하나씩 줄바꿈. 여는 괄호에 맞춰 정렬하지 않는다.
- 긴 메서드 체이닝은 `.` 앞에서 모두 줄바꿈.
- 긴 `throws` 목록은 `throws`부터 다음 줄.
- 이항/삼항 연산자는 다음 줄 맨 앞.
- 제어문은 한 줄이어도 중괄호 필수.
- K&R 중괄호: `} else {`, `} catch (...) {`. 빈 블록은 `{}` 허용.
- `package` 뒤, import 그룹 사이, 메서드 사이에 빈 줄. 연속 빈 줄은 최대 1줄.
- 파일 끝은 LF 개행, 줄 끝 공백 금지.

## 공백

- `if (`, `for (`, `catch (`처럼 키워드 뒤는 띄운다.
- `findPost(id)`처럼 메서드/생성자 이름 뒤는 붙인다.
- 이항/삼항 연산자 앞뒤, `,` 뒤, `for`의 `;` 뒤는 띄운다.
- 형변환 뒤는 띄운다: `(String) value`.
- 배열 초기화 `{` 앞은 띄운다: `new int[] {1, 2}`.
- 단항 연산자는 붙인다: `i++`, `!isValid`.
- `//` 뒤는 띄운다.

## import

- 와일드카드(`*`) 금지. Spotless가 풀어 주지 않으므로 직접 지킨다.
- static import 먼저, 빈 줄 하나, 나머지는 한 묶음. 각 묶음은 알파벳순.

```java
import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.Entity;
import java.util.List;
import org.sopt.post.domain.Post;
```