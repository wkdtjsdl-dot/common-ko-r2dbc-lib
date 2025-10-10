package com.idrsys.common.kor2dbc.vo

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Nested

@DisplayName("YNEnum 테스트")
class YNEnumTest {

    // 테스트용 도메인 모델
    data class User(
        val id: String,
        val name: String,
        val isActive: YNEnum,
        val canLogin: YNEnum,
        val isDeleted: YNEnum = YNEnum.N
    )

    data class Resource(
        val id: Long,
        val name: String,
        val useYn: YNEnum,
        val readPermission: YNEnum = YNEnum.Y,
        val writePermission: YNEnum = YNEnum.N
    )

    @Nested
    @DisplayName("invoke() 연산자 테스트")
    inner class InvokeOperatorTest {

        @Test
        @DisplayName("활성 사용자의 isActive를 invoke하면 true를 반환한다")
        fun `활성 사용자의 isActive를 invoke하면 true를 반환한다`() {
            // given
            val user = User(
                id = "U001",
                name = "홍길동",
                isActive = YNEnum.Y,
                canLogin = YNEnum.Y
            )

            // when
            val result = user.isActive()

            // then
            assertTrue(result)
        }

        @Test
        @DisplayName("비활성 사용자의 isActive를 invoke하면 false를 반환한다")
        fun `비활성 사용자의 isActive를 invoke하면 false를 반환한다`() {
            // given
            val user = User(
                id = "U002",
                name = "김철수",
                isActive = YNEnum.N,
                canLogin = YNEnum.N
            )

            // when
            val result = user.isActive()

            // then
            assertFalse(result)
        }

        @Test
        @DisplayName("사용자 활성 상태를 조건문에서 직접 검사할 수 있다")
        fun `사용자 활성 상태를 조건문에서 직접 검사할 수 있다`() {
            // given
            val activeUser = User("U001", "홍길동", YNEnum.Y, YNEnum.Y)
            val inactiveUser = User("U002", "김철수", YNEnum.N, YNEnum.N)

            // when & then
            if (activeUser.isActive()) {
                assertTrue(true, "활성 사용자는 true여야 합니다")
            } else {
                fail("활성 사용자는 true를 반환해야 합니다")
            }

            if (!inactiveUser.isActive()) {
                assertTrue(true, "비활성 사용자는 false여야 합니다")
            } else {
                fail("비활성 사용자는 false를 반환해야 합니다")
            }
        }
    }

    @Nested
    @DisplayName("isYes 프로퍼티 테스트")
    inner class IsYesPropertyTest {

        @Test
        @DisplayName("리소스의 사용 여부를 isYes로 확인할 수 있다")
        fun `리소스의 사용 여부를 isYes로 확인할 수 있다`() {
            // given
            val activeResource = Resource(1L, "API Gateway", YNEnum.Y)
            val inactiveResource = Resource(2L, "Old Service", YNEnum.N)

            // when & then
            assertTrue(activeResource.useYn.isYes)
            assertFalse(inactiveResource.useYn.isYes)
        }

        @Test
        @DisplayName("사용자의 로그인 가능 여부를 isYes로 확인할 수 있다")
        fun `사용자의 로그인 가능 여부를 isYes로 확인할 수 있다`() {
            // given
            val user = User(
                id = "U001",
                name = "홍길동",
                isActive = YNEnum.Y,
                canLogin = YNEnum.Y
            )

            // when
            val canLogin = user.canLogin.isYes

            // then
            assertTrue(canLogin)
        }

        @Test
        @DisplayName("isYes를 사용하여 필터링할 수 있다")
        fun `isYes를 사용하여 필터링할 수 있다`() {
            // given
            val users = listOf(
                User("U001", "홍길동", YNEnum.Y, YNEnum.Y),
                User("U002", "김철수", YNEnum.N, YNEnum.N),
                User("U003", "이영희", YNEnum.Y, YNEnum.Y)
            )

            // when
            val activeUsers = users.filter { it.isActive.isYes }

            // then
            assertEquals(2, activeUsers.size)
            assertEquals(listOf("홍길동", "이영희"), activeUsers.map { it.name })
        }
    }

    @Nested
    @DisplayName("not() 연산자 테스트")
    inner class NotOperatorTest {

        @Test
        @DisplayName("사용자의 활성 상태를 반전시킬 수 있다")
        fun `사용자의 활성 상태를 반전시킬 수 있다`() {
            // given
            val user = User("U001", "홍길동", YNEnum.Y, YNEnum.Y)

            // when
            val invertedStatus = !user.isActive

            // then
            assertEquals(YNEnum.N, invertedStatus)
        }

        @Test
        @DisplayName("삭제되지 않은 사용자를 not 연산으로 확인할 수 있다")
        fun `삭제되지 않은 사용자를 not 연산으로 확인할 수 있다`() {
            // given
            val user = User(
                id = "U001",
                name = "홍길동",
                isActive = YNEnum.Y,
                canLogin = YNEnum.Y,
                isDeleted = YNEnum.N
            )

            // when
            val isNotDeleted = !user.isDeleted

            // then
            assertEquals(YNEnum.Y, isNotDeleted)
            assertTrue(isNotDeleted())
        }

        @Test
        @DisplayName("not 연산을 두 번 적용하면 원래 값이 된다")
        fun `not 연산을 두 번 적용하면 원래 값이 된다`() {
            // given
            val resource = Resource(1L, "API Gateway", YNEnum.Y)

            // when
            val doubleNot = !!resource.useYn

            // then
            assertEquals(resource.useYn, doubleNot)
        }
    }

    @Nested
    @DisplayName("and() infix 함수 테스트")
    inner class AndInfixTest {

        @Test
        @DisplayName("활성이면서 로그인 가능한 사용자를 and 연산으로 확인할 수 있다")
        fun `활성이면서 로그인 가능한 사용자를 and 연산으로 확인할 수 있다`() {
            // given
            val user = User("U001", "홍길동", YNEnum.Y, YNEnum.Y)

            // when
            val canAccess = user.isActive and user.canLogin

            // then
            assertEquals(YNEnum.Y, canAccess)
            assertTrue(canAccess())
        }

        @Test
        @DisplayName("활성이지만 로그인 불가능한 사용자는 and 연산 결과가 N이다")
        fun `활성이지만 로그인 불가능한 사용자는 and 연산 결과가 N이다`() {
            // given
            val user = User("U001", "홍길동", YNEnum.Y, YNEnum.N)

            // when
            val canAccess = user.isActive and user.canLogin

            // then
            assertEquals(YNEnum.N, canAccess)
            assertFalse(canAccess())
        }

        @Test
        @DisplayName("리소스의 읽기와 쓰기 권한을 and로 확인할 수 있다")
        fun `리소스의 읽기와 쓰기 권한을 and로 확인할 수 있다`() {
            // given
            val readOnlyResource = Resource(
                id = 1L,
                name = "Public API",
                useYn = YNEnum.Y,
                readPermission = YNEnum.Y,
                writePermission = YNEnum.N
            )

            // when
            val hasFullPermission = readOnlyResource.readPermission and readOnlyResource.writePermission

            // then
            assertEquals(YNEnum.N, hasFullPermission)
        }

        @Test
        @DisplayName("여러 조건을 and로 체이닝할 수 있다")
        fun `여러 조건을 and로 체이닝할 수 있다`() {
            // given
            val user = User(
                id = "U001",
                name = "홍길동",
                isActive = YNEnum.Y,
                canLogin = YNEnum.Y,
                isDeleted = YNEnum.N
            )

            // when
            val canAccess = user.isActive and user.canLogin and !user.isDeleted

            // then
            assertEquals(YNEnum.Y, canAccess)
            assertTrue(canAccess())
        }
    }

    @Nested
    @DisplayName("or() infix 함수 테스트")
    inner class OrInfixTest {

        @Test
        @DisplayName("읽기 또는 쓰기 권한이 있는지 or로 확인할 수 있다")
        fun `읽기 또는 쓰기 권한이 있는지 or로 확인할 수 있다`() {
            // given
            val readOnlyResource = Resource(
                id = 1L,
                name = "Public API",
                useYn = YNEnum.Y,
                readPermission = YNEnum.Y,
                writePermission = YNEnum.N
            )

            // when
            val hasAnyPermission = readOnlyResource.readPermission or readOnlyResource.writePermission

            // then
            assertEquals(YNEnum.Y, hasAnyPermission)
            assertTrue(hasAnyPermission())
        }

        @Test
        @DisplayName("모든 권한이 없으면 or 결과도 N이다")
        fun `모든 권한이 없으면 or 결과도 N이다`() {
            // given
            val noPermissionResource = Resource(
                id = 1L,
                name = "Restricted API",
                useYn = YNEnum.N,
                readPermission = YNEnum.N,
                writePermission = YNEnum.N
            )

            // when
            val hasAnyPermission = noPermissionResource.readPermission or noPermissionResource.writePermission

            // then
            assertEquals(YNEnum.N, hasAnyPermission)
        }

        @Test
        @DisplayName("여러 조건을 or로 체이닝할 수 있다")
        fun `여러 조건을 or로 체이닝할 수 있다`() {
            // given
            val user1 = User("U001", "홍길동", YNEnum.N, YNEnum.N)
            val user2 = User("U002", "김철수", YNEnum.N, YNEnum.N)
            val user3 = User("U003", "이영희", YNEnum.Y, YNEnum.Y)

            // when
            val hasActiveUser = user1.isActive or user2.isActive or user3.isActive

            // then
            assertEquals(YNEnum.Y, hasActiveUser)
        }
    }

    @Nested
    @DisplayName("from(Boolean) 함수 테스트")
    inner class FromBooleanTest {

        @Test
        @DisplayName("Boolean 조건 결과를 YNEnum으로 변환할 수 있다")
        fun `Boolean 조건 결과를 YNEnum으로 변환할 수 있다`() {
            // given
            val age = 25

            // when
            val isAdult = YNEnum.from(age >= 20)

            // then
            assertEquals(YNEnum.Y, isAdult)
        }

        @Test
        @DisplayName("사용자 이름 존재 여부를 YNEnum으로 변환할 수 있다")
        fun `사용자 이름 존재 여부를 YNEnum으로 변환할 수 있다`() {
            // given
            val userName: String? = "홍길동"

            // when
            val hasName = YNEnum.from(userName != null && userName.isNotBlank())

            // then
            assertEquals(YNEnum.Y, hasName)
        }
    }

    @Nested
    @DisplayName("from(String) 함수 테스트")
    inner class FromStringTest {

        @Test
        @DisplayName("API 파라미터 Y를 YNEnum으로 변환할 수 있다")
        fun `API 파라미터 Y를 YNEnum으로 변환할 수 있다`() {
            // given (API에서 받은 파라미터)
            val useYnParam = "Y"

            // when
            val user = User(
                id = "U001",
                name = "홍길동",
                isActive = YNEnum.from(useYnParam),
                canLogin = YNEnum.Y
            )

            // then
            assertEquals(YNEnum.Y, user.isActive)
            assertTrue(user.isActive())
        }

        @Test
        @DisplayName("다양한 true 문자열을 YNEnum.Y로 변환할 수 있다")
        fun `다양한 true 문자열을 YNEnum Y로 변환할 수 있다`() {
            // given
            val trueVariations = listOf("Y", "y", "YES", "yes", "TRUE", "true", "1")

            // when
            val results = trueVariations.map { YNEnum.from(it) }

            // then
            assertTrue(results.all { it == YNEnum.Y })
        }

        @Test
        @DisplayName("다양한 false 문자열을 YNEnum.N으로 변환할 수 있다")
        fun `다양한 false 문자열을 YNEnum N으로 변환할 수 있다`() {
            // given
            val falseVariations = listOf("N", "n", "NO", "no", "FALSE", "false", "0", "", "UNKNOWN")

            // when
            val results = falseVariations.map { YNEnum.from(it) }

            // then
            assertTrue(results.all { it == YNEnum.N })
        }
    }

    @Nested
    @DisplayName("Boolean.toYN() 확장 함수 테스트")
    inner class BooleanToYNExtensionTest {

        @Test
        @DisplayName("Boolean 비즈니스 로직 결과를 toYN으로 YNEnum으로 변환할 수 있다")
        fun `Boolean 비즈니스 로직 결과를 toYN으로 YNEnum으로 변환할 수 있다`() {
            // given
            val loginAttempts = 3
            val maxAttempts = 5

            // when
            val canRetry = (loginAttempts < maxAttempts).toYN()

            // then
            assertEquals(YNEnum.Y, canRetry)
            assertTrue(canRetry())
        }

        @Test
        @DisplayName("복잡한 Boolean 조건을 toYN으로 변환할 수 있다")
        fun `복잡한 Boolean 조건을 toYN으로 변환할 수 있다`() {
            // given
            val user = User("U001", "홍길동", YNEnum.Y, YNEnum.Y)

            // when
            val hasAccess = (user.isActive() && user.canLogin()).toYN()

            // then
            assertEquals(YNEnum.Y, hasAccess)
        }
    }

    @Nested
    @DisplayName("Collection<YNEnum>.allY() 확장 함수 테스트")
    inner class CollectionAllYExtensionTest {

        @Test
        @DisplayName("모든 사용자가 활성 상태인지 allY로 확인할 수 있다")
        fun `모든 사용자가 활성 상태인지 allY로 확인할 수 있다`() {
            // given
            val users = listOf(
                User("U001", "홍길동", YNEnum.Y, YNEnum.Y),
                User("U002", "김철수", YNEnum.Y, YNEnum.Y),
                User("U003", "이영희", YNEnum.Y, YNEnum.Y)
            )

            // when
            val allActive = users.map { it.isActive }.allY()

            // then
            assertTrue(allActive)
        }

        @Test
        @DisplayName("하나라도 비활성 사용자가 있으면 allY는 false를 반환한다")
        fun `하나라도 비활성 사용자가 있으면 allY는 false를 반환한다`() {
            // given
            val users = listOf(
                User("U001", "홍길동", YNEnum.Y, YNEnum.Y),
                User("U002", "김철수", YNEnum.N, YNEnum.N),
                User("U003", "이영희", YNEnum.Y, YNEnum.Y)
            )

            // when
            val allActive = users.map { it.isActive }.allY()

            // then
            assertFalse(allActive)
        }

        @Test
        @DisplayName("모든 리소스가 사용 가능한지 allY로 확인할 수 있다")
        fun `모든 리소스가 사용 가능한지 allY로 확인할 수 있다`() {
            // given
            val resources = listOf(
                Resource(1L, "API Gateway", YNEnum.Y),
                Resource(2L, "Auth Service", YNEnum.Y),
                Resource(3L, "Data Service", YNEnum.Y)
            )

            // when
            val allUsable = resources.map { it.useYn }.allY()

            // then
            assertTrue(allUsable)
        }

        @Test
        @DisplayName("빈 사용자 목록은 allY가 true를 반환한다")
        fun `빈 사용자 목록은 allY가 true를 반환한다`() {
            // given
            val users = emptyList<User>()

            // when
            val allActive = users.map { it.isActive }.allY()

            // then
            assertTrue(allActive)
        }
    }

    @Nested
    @DisplayName("Collection<YNEnum>.anyY() 확장 함수 테스트")
    inner class CollectionAnyYExtensionTest {

        @Test
        @DisplayName("하나라도 활성 사용자가 있는지 anyY로 확인할 수 있다")
        fun `하나라도 활성 사용자가 있는지 anyY로 확인할 수 있다`() {
            // given
            val users = listOf(
                User("U001", "홍길동", YNEnum.N, YNEnum.N),
                User("U002", "김철수", YNEnum.Y, YNEnum.Y),
                User("U003", "이영희", YNEnum.N, YNEnum.N)
            )

            // when
            val hasActiveUser = users.map { it.isActive }.anyY()

            // then
            assertTrue(hasActiveUser)
        }

        @Test
        @DisplayName("모든 사용자가 비활성이면 anyY는 false를 반환한다")
        fun `모든 사용자가 비활성이면 anyY는 false를 반환한다`() {
            // given
            val users = listOf(
                User("U001", "홍길동", YNEnum.N, YNEnum.N),
                User("U002", "김철수", YNEnum.N, YNEnum.N),
                User("U003", "이영희", YNEnum.N, YNEnum.N)
            )

            // when
            val hasActiveUser = users.map { it.isActive }.anyY()

            // then
            assertFalse(hasActiveUser)
        }

        @Test
        @DisplayName("사용 가능한 리소스가 하나라도 있는지 anyY로 확인할 수 있다")
        fun `사용 가능한 리소스가 하나라도 있는지 anyY로 확인할 수 있다`() {
            // given
            val resources = listOf(
                Resource(1L, "Old API", YNEnum.N),
                Resource(2L, "Legacy Service", YNEnum.N),
                Resource(3L, "New Service", YNEnum.Y)
            )

            // when
            val hasUsableResource = resources.map { it.useYn }.anyY()

            // then
            assertTrue(hasUsableResource)
        }

        @Test
        @DisplayName("빈 사용자 목록은 anyY가 false를 반환한다")
        fun `빈 사용자 목록은 anyY가 false를 반환한다`() {
            // given
            val users = emptyList<User>()

            // when
            val hasActiveUser = users.map { it.isActive }.anyY()

            // then
            assertFalse(hasActiveUser)
        }
    }

    @Nested
    @DisplayName("toDisplayText() 함수 테스트")
    inner class ToDisplayTextTest {

        @Test
        @DisplayName("활성 사용자 상태를 표시 텍스트로 변환할 수 있다")
        fun `활성 사용자 상태를 표시 텍스트로 변환할 수 있다`() {
            // given
            val user = User("U001", "홍길동", YNEnum.Y, YNEnum.Y)

            // when
            val statusText = user.isActive.toDisplayText()

            // then
            assertEquals("활성", statusText)
        }

        @Test
        @DisplayName("비활성 리소스 상태를 표시 텍스트로 변환할 수 있다")
        fun `비활성 리소스 상태를 표시 텍스트로 변환할 수 있다`() {
            // given
            val resource = Resource(1L, "Old Service", YNEnum.N)

            // when
            val statusText = resource.useYn.toDisplayText()

            // then
            assertEquals("비활성", statusText)
        }
    }

    @Nested
    @DisplayName("실제 사용 시나리오 테스트")
    inner class RealWorldScenarioTest {

        @Test
        @DisplayName("사용자 접근 권한을 복합 조건으로 검증할 수 있다")
        fun `사용자 접근 권한을 복합 조건으로 검증할 수 있다`() {
            // given
            val user = User(
                id = "U001",
                name = "홍길동",
                isActive = YNEnum.Y,
                canLogin = YNEnum.Y,
                isDeleted = YNEnum.N
            )

            // when
            val canAccess = user.isActive and user.canLogin and !user.isDeleted

            // then
            assertEquals(YNEnum.Y, canAccess)
            assertTrue(canAccess.isYes)
            assertTrue(canAccess())
            assertEquals("활성", canAccess.toDisplayText())
        }

        @Test
        @DisplayName("API 파라미터로 받은 문자열로 사용자를 필터링할 수 있다")
        fun `API 파라미터로 받은 문자열로 사용자를 필터링할 수 있다`() {
            // given (API 요청 파라미터)
            val isActiveParam = "Y"
            val canLoginParam = "Y"

            val users = listOf(
                User("U001", "홍길동", YNEnum.Y, YNEnum.Y),
                User("U002", "김철수", YNEnum.N, YNEnum.Y),
                User("U003", "이영희", YNEnum.Y, YNEnum.N),
                User("U004", "박영수", YNEnum.Y, YNEnum.Y)
            )

            // when
            val targetIsActive = YNEnum.from(isActiveParam)
            val targetCanLogin = YNEnum.from(canLoginParam)

            val filteredUsers = users.filter {
                it.isActive == targetIsActive && it.canLogin == targetCanLogin
            }

            // then
            assertEquals(2, filteredUsers.size)
            assertEquals(listOf("홍길동", "박영수"), filteredUsers.map { it.name })
        }

        @Test
        @DisplayName("리소스 권한을 체크하여 접근 가능 여부를 판단할 수 있다")
        fun `리소스 권한을 체크하여 접근 가능 여부를 판단할 수 있다`() {
            // given
            val resource = Resource(
                id = 1L,
                name = "User Management API",
                useYn = YNEnum.Y,
                readPermission = YNEnum.Y,
                writePermission = YNEnum.Y
            )

            // when
            val canRead = resource.useYn and resource.readPermission
            val canWrite = resource.useYn and resource.writePermission
            val hasAnyPermission = resource.readPermission or resource.writePermission

            // then
            assertTrue(canRead())
            assertTrue(canWrite())
            assertTrue(hasAnyPermission())
        }

        @Test
        @DisplayName("여러 사용자의 상태를 통계로 확인할 수 있다")
        fun `여러 사용자의 상태를 통계로 확인할 수 있다`() {
            // given
            val users = listOf(
                User("U001", "홍길동", YNEnum.Y, YNEnum.Y),
                User("U002", "김철수", YNEnum.Y, YNEnum.N),
                User("U003", "이영희", YNEnum.N, YNEnum.N),
                User("U004", "박영수", YNEnum.Y, YNEnum.Y),
                User("U005", "최민수", YNEnum.N, YNEnum.Y)
            )

            // when
            val allActive = users.map { it.isActive }.allY()
            val hasActiveUser = users.map { it.isActive }.anyY()
            val allCanLogin = users.map { it.canLogin }.allY()
            val hasLoginableUser = users.map { it.canLogin }.anyY()

            // then
            assertFalse(allActive, "모든 사용자가 활성은 아닙니다")
            assertTrue(hasActiveUser, "활성 사용자가 존재합니다")
            assertFalse(allCanLogin, "모든 사용자가 로그인 가능한 것은 아닙니다")
            assertTrue(hasLoginableUser, "로그인 가능한 사용자가 존재합니다")
        }

        @Test
        @DisplayName("Boolean 로직과 YNEnum을 함께 사용할 수 있다")
        fun `Boolean 로직과 YNEnum을 함께 사용할 수 있다`() {
            // given
            val user = User("U001", "홍길동", YNEnum.Y, YNEnum.Y, YNEnum.N)
            val hasPermission = true
            val isWorkingHours = true

            // when
            val canAccess = user.isActive() &&
                           user.canLogin() &&
                           !user.isDeleted() &&
                           hasPermission &&
                           isWorkingHours

            // then
            assertTrue(canAccess)

            // YNEnum으로 변환
            val accessYn = canAccess.toYN()
            assertEquals(YNEnum.Y, accessYn)
            assertEquals("활성", accessYn.toDisplayText())
        }
    }
}
