package xuganquan.app.fastaskai.helps

import java.nio.charset.Charset
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec


object CryptHelper {
    /** 加密key  */
    private var PASSWORD_ENC_SECRET = "fastaskai0000000"
    /** 加密算法 */
    private const val KEY_ALGORITHM = "AES"
    /** 字符编码 */
    private val CHARSET = Charset.forName("UTF-8")
    /** 加解密算法/工作模式/填充方式 */
    private const val CIPHER_ALGORITHM = "AES/CBC/PKCS7Padding"

    /**
     * 对字符串加密
     * @param data  源字符串
     * @return  加密后的字符串
     */
    fun encrypt(context:String): String {
        var ret=""
        try {
            val cipher = Cipher.getInstance(CIPHER_ALGORITHM)
            val byteArray = PASSWORD_ENC_SECRET.toByteArray(CHARSET)
            val keySpec = SecretKeySpec(byteArray, KEY_ALGORITHM)
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, IvParameterSpec(byteArray))
            val encrypted = cipher.doFinal(context.toByteArray(CHARSET))
            ret=Base64.getEncoder().encodeToString(encrypted)
        }catch (_: Exception){}
        return ret
    }

    /**
     * 对字符串解密
     * @param data  已被加密的字符串
     * @return  解密得到的字符串
     */

    fun decrypt(context:String): String {
        var ret=""
        try {
            val encrypted = Base64.getDecoder().decode(context.toByteArray(CHARSET))
            val cipher = Cipher.getInstance(CIPHER_ALGORITHM)
            val byteArray = PASSWORD_ENC_SECRET.toByteArray(CHARSET)
            val keySpec = SecretKeySpec(byteArray, KEY_ALGORITHM)
            cipher.init(Cipher.DECRYPT_MODE, keySpec, IvParameterSpec(byteArray))
            val original = cipher.doFinal(encrypted)
            ret=String(original, CHARSET)
        }catch (_: Exception){}
        return ret
    }
}