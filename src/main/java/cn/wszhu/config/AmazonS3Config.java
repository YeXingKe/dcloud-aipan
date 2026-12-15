package cn.wszhu.config;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.Protocol;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(SiloConfig.class)
public class AmazonS3Config {

    // amazonS3 被声明为 final，只能在构造方法里赋值
    private final SiloConfig siloConfig;

    public AmazonS3Config(SiloConfig siloConfig) {
        this.siloConfig = siloConfig;
    }

    @Bean(name = "amazonS3Client")
    public AmazonS3 getClient() {
        ClientConfiguration config = new ClientConfiguration();
        config.setProtocol(Protocol.HTTP);
        config.setConnectionTimeout(5000);
        config.setUseExpectContinue(true);

        return AmazonS3ClientBuilder.standard()
                .withClientConfiguration(config)
                .withCredentials(new AWSStaticCredentialsProvider(
                        new BasicAWSCredentials(
                                siloConfig.getAccessKey(),
                                siloConfig.getSecretKey())))
                .withEndpointConfiguration(new AwsClientBuilder.EndpointConfiguration(
                        siloConfig.getEndpoint(),
                        Regions.US_EAST_1.getName()))
                .withPathStyleAccessEnabled(true)
                .build();
    }
}