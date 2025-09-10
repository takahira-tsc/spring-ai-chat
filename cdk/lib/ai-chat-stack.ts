import * as cdk from 'aws-cdk-lib';
import * as ec2 from 'aws-cdk-lib/aws-ec2';
import * as ecs from 'aws-cdk-lib/aws-ecs';
import * as elbv2 from 'aws-cdk-lib/aws-elasticloadbalancingv2';
import * as logs from 'aws-cdk-lib/aws-logs';
import { Construct } from 'constructs';

export class AiChatStack extends cdk.Stack {
  constructor(scope: Construct, id: string, props?: cdk.StackProps) {
    super(scope, id, props);

    // VPC
    const vpc = new ec2.Vpc(this, 'AiChatVpc', {
      maxAzs: 2,
      natGateways: 1,
    });

    // ECS Cluster
    const cluster = new ecs.Cluster(this, 'AiChatCluster', {
      vpc,
    });
    cluster.enableFargateCapacityProviders();

    // CloudWatch Log Group
    const logGroup = new logs.LogGroup(this, 'AiChatLogGroup', {
      retention: logs.RetentionDays.ONE_WEEK,
      removalPolicy: cdk.RemovalPolicy.DESTROY,
    });

    // Task Definition
    const taskDefinition = new ecs.FargateTaskDefinition(this, 'AiChatTaskDef', {
      memoryLimitMiB: 1024,
      cpu: 512,
    });

    // Container
    const container = taskDefinition.addContainer('AiChatContainer', {
      image: ecs.ContainerImage.fromAsset('../app'),
      logging: ecs.LogDrivers.awsLogs({
        streamPrefix: 'ai-chat',
        logGroup,
      }),
      environment: {
        SERVER_PORT: '8080',
      },
    });

    container.addPortMappings({
      containerPort: 8080,
      protocol: ecs.Protocol.TCP,
    });

    // Fargate Service
    const service = new ecs.FargateService(this, 'AiChatService', {
      cluster,
      taskDefinition,
      desiredCount: 1,
      assignPublicIp: false,
      minHealthyPercent: 100,
    });

    // Security Group for ALB
    const albSg = new ec2.SecurityGroup(this, 'AlbSg', {
      vpc,
      allowAllOutbound: true,
      description: 'Security group for the application load balancer',
    });

    albSg.addIngressRule(
      ec2.Peer.ipv4('217.178.136.156/32'),
      ec2.Port.tcp(80),
      'Allow HTTP traffic from specific IPv4 for redirection'
    );
    albSg.addIngressRule(
      ec2.Peer.ipv4('217.178.136.156/32'),
      ec2.Port.tcp(443),
      'Allow HTTPS traffic from specific IPv4'
    );
    
    // Application Load Balancer
    const alb = new elbv2.ApplicationLoadBalancer(this, 'AiChatALB', {
      vpc,
      internetFacing: true,
      securityGroup: albSg,
    });

    // Target Group
    const targetGroup = new elbv2.ApplicationTargetGroup(this, 'AiChatTargetGroup', {
      port: 8080,
      vpc,
      protocol: elbv2.ApplicationProtocol.HTTP,
      targetType: elbv2.TargetType.IP,
      healthCheck: {
        path: '/',
        healthyHttpCodes: '200,302',
      },
    });

    // Add service to target group
    service.attachToApplicationTargetGroup(targetGroup);

    // HTTPS Listener (requires certificate)
    alb.addListener('HttpsListener', {
      port: 443,
      protocol: elbv2.ApplicationProtocol.HTTPS,
      open: false,
      certificates: [
        // Certificate ARN should be provided via context or parameter
        elbv2.ListenerCertificate.fromArn(
          this.node.tryGetContext('certificateArn') || 
          'arn:aws:acm:region:account:certificate/certificate-id'
        ),
      ],
      defaultTargetGroups: [targetGroup],
    });

    // HTTP Listener (redirect to HTTPS)
    alb.addListener('HttpListener', {
      port: 80,
      protocol: elbv2.ApplicationProtocol.HTTP,
      open: false,
      defaultAction: elbv2.ListenerAction.redirect({
        protocol: 'HTTPS',
        port: '443',
        permanent: true,
      }),
    });

    // Output ALB DNS name
    new cdk.CfnOutput(this, 'LoadBalancerDNS', {
      value: alb.loadBalancerDnsName,
      description: 'DNS name of the load balancer',
    });
  }
}