import { useQuery } from '@tanstack/react-query'
import {
  Grid,
  Paper,
  Typography,
  Card,
  CardContent,
  CircularProgress,
  Box,
} from '@mui/material'
import { api } from '../../api/axios'

export default function Dashboard() {
  const { data, isLoading } = useQuery({
    queryKey: ['dashboard'],
    queryFn: async () => {
      const response = await api.get('/reports/dashboard')
      return response.data.data
    },
  })

  if (isLoading) {
    return (
      <Box display="flex" justifyContent="center" p={4}>
        <CircularProgress />
      </Box>
    )
  }

  const stats = [
    { title: 'Invoices This Month', value: data?.totalInvoicesThisMonth || 0 },
    { title: 'Unpaid Invoices', value: data?.unpaidInvoices || 0 },
    { title: 'Total Amount (Month)', value: `$${data?.totalAmountThisMonth || 0}` },
    { title: 'Reconciliation Rate', value: `${data?.reconciliationRate || 0}%` },
  ]

  return (
    <div>
      <Typography variant="h4" gutterBottom>
        Dashboard
      </Typography>
      <Grid container spacing={3} sx={{ mt: 2 }}>
        {stats.map((stat) => (
          <Grid item xs={12} sm={6} md={3} key={stat.title}>
            <Card>
              <CardContent>
                <Typography color="textSecondary" gutterBottom>
                  {stat.title}
                </Typography>
                <Typography variant="h4">{stat.value}</Typography>
              </CardContent>
            </Card>
          </Grid>
        ))}
      </Grid>
    </div>
  )
}

